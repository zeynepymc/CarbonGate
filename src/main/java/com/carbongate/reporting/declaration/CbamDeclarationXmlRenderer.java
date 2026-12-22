package com.carbongate.reporting.declaration;

import com.carbongate.reporting.carbonprice.CarbonPriceDtos.CarbonPriceResponse;
import com.carbongate.reporting.declaration.CbamDeclarationReport.CnCodeSummary;
import com.carbongate.reporting.declaration.CbamDeclarationReport.VerifiedGoodItem;
import org.springframework.stereotype.Component;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamWriter;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

/** Pure-JDK StAX XML renderer for annual CBAM declaration exports. */
@Component
public class CbamDeclarationXmlRenderer {

    private final XMLOutputFactory outputFactory = XMLOutputFactory.newFactory();

    public String render(CbamDeclarationReport report) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            XMLStreamWriter w = outputFactory.createXMLStreamWriter(buffer, StandardCharsets.UTF_8.name());
            w.writeStartDocument(StandardCharsets.UTF_8.name(), "1.0");
            w.writeStartElement("cbamDeclaration");
            w.writeAttribute("year", String.valueOf(report.declarationYear()));
            w.writeAttribute("companyId", report.companyId().toString());
            w.writeAttribute("generatedAt", report.generatedAt().toString());

            writeSummary(w, report);
            writeGoodsByCnCode(w, report);
            writeVerifiedItems(w, report);
            writeCarbonPrices(w, report);

            w.writeEndElement();
            w.writeEndDocument();
            w.flush();
            w.close();
            return buffer.toString(StandardCharsets.UTF_8);
        } catch (XMLStreamException e) {
            throw new IllegalStateException("Failed to serialize CBAM declaration XML", e);
        }
    }

    private static void writeSummary(XMLStreamWriter w, CbamDeclarationReport r) throws XMLStreamException {
        w.writeStartElement("summary");
        elem(w, "verifiedGoodsCount", String.valueOf(r.verifiedGoodsCount()));
        elem(w, "totalQuantityTonnes", decimal(r.totalQuantityTonnes()));
        elem(w, "totalEmbeddedEmissionsTco2e", decimal(r.totalEmbeddedEmissionsTco2e()));
        elem(w, "totalCarbonPricePaidEur", decimal(r.totalCarbonPricePaidEur()));
        elemIfPresent(w, "certificatePriceEur", decimal(r.certificatePriceEur()));
        elemIfPresent(w, "carbonPriceDeductionTco2e", decimal(r.carbonPriceDeductionTco2e()));
        elem(w, "netCbamCertificatesRequired", decimal(r.netCbamCertificatesRequired()));
        w.writeEndElement();
    }

    private static void writeGoodsByCnCode(XMLStreamWriter w, CbamDeclarationReport r) throws XMLStreamException {
        w.writeStartElement("goodsByCnCode");
        for (CnCodeSummary g : r.goodsByCnCode()) {
            w.writeStartElement("group");
            elem(w, "cnCode", g.cnCode());
            elem(w, "category", g.category().name());
            elem(w, "snapshotCount", String.valueOf(g.snapshotCount()));
            elem(w, "totalQuantityTonnes", decimal(g.totalQuantityTonnes()));
            elem(w, "weightedSpecificDirect", decimal(g.weightedSpecificDirect()));
            elem(w, "weightedSpecificIndirect", decimal(g.weightedSpecificIndirect()));
            elem(w, "weightedSpecificCbamRelevant", decimal(g.weightedSpecificCbamRelevant()));
            elem(w, "totalEmbeddedEmissionsTco2e", decimal(g.totalEmbeddedEmissionsTco2e()));
            w.writeEndElement();
        }
        w.writeEndElement();
    }

    private static void writeVerifiedItems(XMLStreamWriter w, CbamDeclarationReport r) throws XMLStreamException {
        w.writeStartElement("verifiedItems");
        for (VerifiedGoodItem item : r.items()) {
            w.writeStartElement("item");
            elem(w, "snapshotId", item.snapshotId().toString());
            elem(w, "batchId", item.batchId().toString());
            elem(w, "installationId", item.installationId().toString());
            elem(w, "cnCode", item.cnCode());
            elem(w, "category", item.category().name());
            elem(w, "quantityTonnes", decimal(item.quantityTonnes()));
            elem(w, "periodStart", item.periodStart().toString());
            elem(w, "periodEnd", item.periodEnd().toString());
            elem(w, "specificDirect", decimal(item.specificDirect()));
            elem(w, "specificIndirect", decimal(item.specificIndirect()));
            elem(w, "specificCbamRelevant", decimal(item.specificCbamRelevant()));
            elem(w, "embeddedCbamRelevant", decimal(item.embeddedCbamRelevant()));
            elem(w, "verifierName", item.verifierName());
            elemIfPresent(w, "accreditationId", item.accreditationId());
            elem(w, "contentHash", item.contentHash());
            elem(w, "lockedAt", item.lockedAt().toString());
            w.writeEndElement();
        }
        w.writeEndElement();
    }

    private static void writeCarbonPrices(XMLStreamWriter w, CbamDeclarationReport r) throws XMLStreamException {
        w.writeStartElement("carbonPrices");
        for (CarbonPriceResponse cp : r.carbonPrices()) {
            w.writeStartElement("entry");
            elem(w, "id", cp.id().toString());
            elem(w, "installationId", cp.installationId().toString());
            elem(w, "instrumentName", cp.instrumentName());
            elem(w, "countryCode", cp.countryCode());
            elem(w, "reportingYear", String.valueOf(cp.reportingYear()));
            elem(w, "coveredEmissionsTco2e", decimal(cp.coveredEmissionsTco2e()));
            elem(w, "pricePerTco2eEur", decimal(cp.pricePerTco2eEur()));
            elem(w, "rebateEur", decimal(cp.rebateEur()));
            elem(w, "effectiveAmountPaidEur", decimal(cp.effectiveAmountPaidEur()));
            elemIfPresent(w, "evidenceReference", cp.evidenceReference());
            w.writeEndElement();
        }
        w.writeEndElement();
    }

    private static void elem(XMLStreamWriter w, String name, String value) throws XMLStreamException {
        w.writeStartElement(name);
        w.writeCharacters(value);
        w.writeEndElement();
    }

    private static void elemIfPresent(XMLStreamWriter w, String name, String value) throws XMLStreamException {
        if (value != null) {
            elem(w, name, value);
        }
    }

    private static String decimal(BigDecimal value) {
        return value == null ? null : value.toPlainString();
    }
}
