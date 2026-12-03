void main() {
    CSVMapper csvMapper = new CSVMapper();
    Path path = Path.of("/delfin");
    FileReader fileReader = new FileReader(path, csvMapper);

    Controller delfin = new Controller(fileReader);
    ConsoleUI UI = new ConsoleUI(delfin);

    delfin.loadDataFromCsv();

    // Program Start

    IO.println();
    UI.run();

    delfin.saveDataToCsv();
}