package com.example.gramswaraj;

public class DocumentModel {
    String docName;
    String filePath;

    public DocumentModel(String docName, String filePath) {
        this.docName = docName;
        this.filePath = filePath;
    }

    public String getDocName() { return docName; }
    public String getFilePath() { return filePath; }
}