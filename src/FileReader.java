import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class FileReader {
    private final CSVMapper mapper;
    private final Path memberPath;
    private final Path resultPath;
    private final Path staffPath;

    public FileReader(Path dataDir, CSVMapper mapper) {
        this.memberPath = dataDir.resolve("members.csv");
        this.resultPath = dataDir.resolve("results.csv");
        this.staffPath  = dataDir.resolve("staff.csv");
        this.mapper = mapper;
    }

    // Members
    public void saveMembers(List<Member> memberList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(memberPath)) {
            for (Member member : memberList) {
                String line = mapper.memberToCsv(member);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Member> loadMembers() throws IOException {
        List<Member> members = new ArrayList<>();
        if (!Files.exists(memberPath)) {
            return members;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(memberPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                members.add(mapper.csvToMember(line));
            }
            return members;
        }
    }

    // Results
    public void saveResults(List<Result> resultList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(resultPath)) {
            for (Result result : resultList) {
                String line = mapper.resultToCsv(result);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Result> loadResults(List<Member> memberList) throws IOException {
        List<Result> results = new ArrayList<>();
        if (!Files.exists(resultPath)) {
            return results;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(resultPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                results.add(mapper.csvToResult(line, memberList));
            }
            return results;
        }
    }

    // Staff
    public void saveStaffs(List<Staff> staffList) throws IOException {
        try (BufferedWriter bufferedWriter = Files.newBufferedWriter(staffPath)) {
            for (Staff staff : staffList) {
                String line = mapper.staffToCsv(staff);
                bufferedWriter.write(line);
                bufferedWriter.newLine();
            }
        }
    }

    public List<Staff> loadStaffs() throws IOException {
        List<Staff> staffs = new ArrayList<>();
        if (!Files.exists(staffPath)) {
            return staffs;
        }
        try (BufferedReader bufferedReader = Files.newBufferedReader(staffPath)) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                staffs.add(mapper.csvToStaff(line));
            }
            return staffs;
        }
    }


}
