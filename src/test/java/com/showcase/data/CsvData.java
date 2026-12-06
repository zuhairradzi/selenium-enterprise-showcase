package com.showcase.data;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.exceptions.CsvException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Reads data-driven test cases from src/test/resources/testdata/*.csv.
 *
 * WHY CSV: when the cases are a TABLE (inputs + expected result), a CSV is easier to
 * review and extend than Java code - a tester or BA can add a row without touching a test.
 * Builders are better when each test needs ONE object with a few changes (see builders/).
 * CSV files hold KINDS of values ("standard", "blank"), never real passwords.
 */
public final class CsvData {

    private CsvData() {}

    /** All rows except the header, as TestNG @DataProvider rows (one String per column). */
    public static Object[][] rows(String fileName) {
        String path = "/testdata/" + fileName;
        try (InputStream in = CsvData.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Test data file not found on the classpath: " + path);
            }
            try (CSVReader reader = new CSVReaderBuilder(new InputStreamReader(in, StandardCharsets.UTF_8))
                    .withSkipLines(1)
                    .build()) {
                List<String[]> rows = reader.readAll();
                return rows.toArray(new Object[0][]);
            }
        } catch (IOException | CsvException e) {
            throw new IllegalStateException("Cannot read test data file " + path, e);
        }
    }
}
