package be.pxl.qacademy.pdf;

import com.microsoft.playwright.Download;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.IOException;
import java.io.UncheckedIOException;

/** Testhulp die in een certificaat-PDF kijkt: aantal pagina's en tekst. */
public final class CertificatePdf {

	private final int pages;
	private final String text;

	private CertificatePdf(int pages, String text) {
		this.pages = pages;
		this.text = text;
	}

	public static CertificatePdf from(Download download) {
		try (PDDocument document = Loader.loadPDF(download.path().toFile())) {
			return new CertificatePdf(document.getNumberOfPages(), new PDFTextStripper().getText(document));
		} catch (IOException e) {
			throw new UncheckedIOException("Certificaat-PDF lezen mislukt", e);
		}
	}

	public static CertificatePdf from(byte[] bytes) {
		try (PDDocument document = Loader.loadPDF(bytes)) {
			return new CertificatePdf(document.getNumberOfPages(), new PDFTextStripper().getText(document));
		} catch (IOException e) {
			throw new UncheckedIOException("Certificaat-PDF lezen mislukt", e);
		}
	}

	public int pages() {
		return pages;
	}

	/** Alle tekst van het document, met genormaliseerde regeleinden. */
	public String text() {
		return text.replace("\r\n", "\n");
	}
}
