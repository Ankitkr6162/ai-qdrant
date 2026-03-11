package hbi.ai.qdrant.service;


import org.apache.poi.ss.usermodel.*;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelReaderService {

    public List<Document> parseExcelFile(MultipartFile file) throws Exception {
        List<Document> documents = new ArrayList<>();

        try (InputStream inputStream = file.getInputStream();
             Workbook workbook = WorkbookFactory.create(inputStream)) {

            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(0);

            // Read starting from the second row (skipping headers)
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row currentRow = sheet.getRow(i);
                if (currentRow == null) continue;

                StringBuilder rowData = new StringBuilder();

                // Combine column headers with cell values to give the AI context
                for (int j = 0; j < headerRow.getLastCellNum(); j++) {
                    Cell headerCell = headerRow.getCell(j);
                    Cell dataCell = currentRow.getCell(j);

                    String header = headerCell != null ? headerCell.toString() : "Column " + j;
                    String value = dataCell != null ? dataCell.toString() : "";

                    rowData.append(header).append(": ").append(value).append("\n");
                }

                // Create a Spring AI Document for this row
                documents.add(new Document(rowData.toString().trim()));
            }
        }
        return documents;
    }
}
