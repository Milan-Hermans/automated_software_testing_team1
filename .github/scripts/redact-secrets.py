#!/usr/bin/env python3
"""Haalt het wachtwoord van de testaccounts en alle JWT-tokens uit rapporten, logs en traces, vóór ze als artifact
worden bewaard. Gebruik: python3 redact-secrets.py <map-of-bestand> [...]

- Het wachtwoord komt uit de omgevingsvariabele QACADEMY_PASSWORD (ook in JSON-, HTML- en URL-gecodeerde vorm).
- Tokens (access_token, refresh_token, Authorization: Bearer ...) herkennen we aan de vorm van een JWT: eyJ...xxx.yyy.
- Zip-bestanden (Playwright-traces) worden opengemaakt, opgeschoond en opnieuw ingepakt.

Een tekst die niet voorkomt, laat het bestand ongewijzigd. Het script faalt nooit op één bestand: de rapporten
moeten er altijd komen, ook bij een rode run.
"""
import html
import io
import json
import os
import re
import sys
import urllib.parse
import zipfile

PASSWORD_MASK = b"***wachtwoord***"
TOKEN_MASK = b"***token***"
JWT = re.compile(rb"eyJ[A-Za-z0-9_-]{5,}\.[A-Za-z0-9_-]{5,}\.[A-Za-z0-9_-]{5,}")


def password_variants():
    password = os.environ.get("QACADEMY_PASSWORD", "")
    if not password:
        return []
    variants = {
        password,
        json.dumps(password)[1:-1],
        html.escape(password),
        html.escape(password, quote=False),
        urllib.parse.quote(password, safe=""),
        urllib.parse.quote_plus(password),
    }
    # Langste eerst, zodat een gecodeerde vorm niet half vervangen wordt.
    return sorted((v.encode() for v in variants if v), key=len, reverse=True)


def redact(data, passwords):
    count = 0
    for variant in passwords:
        count += data.count(variant)
        data = data.replace(variant, PASSWORD_MASK)
    data, tokens = JWT.subn(TOKEN_MASK, data)
    return data, count + tokens


def redact_zip(raw, passwords):
    total = 0
    out = io.BytesIO()
    with zipfile.ZipFile(io.BytesIO(raw)) as source, zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as target:
        for item in source.infolist():
            content, count = redact(source.read(item.filename), passwords)
            total += count
            target.writestr(item, content)
    return out.getvalue(), total


def redact_file(path, passwords):
    with open(path, "rb") as f:
        raw = f.read()
    if path.endswith(".zip"):
        new, count = redact_zip(raw, passwords)
    else:
        new, count = redact(raw, passwords)
    if count:
        with open(path, "wb") as f:
            f.write(new)
    return count


def files(paths):
    for path in paths:
        if os.path.isfile(path):
            yield path
        for root, _, names in os.walk(path):
            for name in names:
                yield os.path.join(root, name)


def main():
    passwords = password_variants()
    if not passwords:
        print("::warning::QACADEMY_PASSWORD is leeg: enkel tokens worden verwijderd.")
    total = changed = 0
    for path in files(sys.argv[1:]):
        try:
            count = redact_file(path, passwords)
        except Exception as error:  # één kapot bestand mag de andere niet tegenhouden
            print(f"::warning::{path} niet opgeschoond: {error}")
            continue
        if count:
            changed += 1
            total += count
    print(f"Geheimen verwijderd: {total} vervangingen in {changed} bestanden.")


if __name__ == "__main__":
    main()
