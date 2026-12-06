// Allure 3 report config. allure-maven finds this file in the project root and merges
// its own settings (report name, output folder) on top; history goes to
// .allure/history/report/history.jsonl unless historyPath is set here.
//
// WHY categories are read from the JSON file: ONE source of truth. RunInfoListener also
// copies the same file into target/allure-results, where Allure 2 tools look for it.
import { readFileSync } from "node:fs";
import { fileURLToPath } from "node:url";

const categoriesFile = fileURLToPath(new URL("./src/test/resources/allure/categories.json", import.meta.url));

export default {
  // Trend charts use the last 20 runs; older entries are dropped so the file stays small.
  historyLimit: 20,
  categories: {
    rules: JSON.parse(readFileSync(categoriesFile, "utf8")),
  },
};
