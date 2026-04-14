package com.raynx.contract.service;

import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.raynx.contract.entity.Contract;
import com.raynx.transaction.entity.Transaction;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class PdfContractService {

    public byte[] generateContractPdf(Transaction transaction, Contract contract){

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        PdfWriter writer = new PdfWriter(out);
        PdfDocument pdf = new PdfDocument(writer);
        Document document = new Document(pdf);

        document.add(new Paragraph("RAYNX PROPERTY CONTRACT"));
        document.add(new Paragraph("Transaction ID: " + transaction.getId()));
        document.add(new Paragraph("Buyer: " + transaction.getBuyer().getEmail()));
        document.add(new Paragraph("Seller: " + transaction.getProperty().getOwner().getEmail()));
        document.add(new Paragraph("Property: " + transaction.getProperty().getTitle()));
        document.add(new Paragraph("Price: " + transaction.getTotalAmount()));

        document.add(new Paragraph(" "));
        String buyerSign = contract.getBuyerSigned() ? "SIGNED" : "PENDING";
        String sellerSign = contract.getSellerSigned() ? "SIGNED" : "PENDING";

        document.add(new Paragraph("Buyer Signature: " + buyerSign));
        document.add(new Paragraph("Seller Signature: " + sellerSign));

        document.close();

        return out.toByteArray();
    }
}