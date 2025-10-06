//import org.json.JSONObject;
//
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//
//public class FileType {
//
//    private String fileName;
//    private String filePath;
//    private int fileType;
//    private LocalDateTime time;
//    private int owner;
//
//    private static DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");
//
//    //  fileType = 0 -> all public file
//    //  fileType = 1 -> my public file, not downloaded in local
//    //  fileType = 2 -> my public file, downloaded in local
//    //  fileType = 3 -> my private file, not downloaded in local
//    //  fileType = 4 -> my private file, downloaded in local
//    //  fileType = 5 -> requested file (not granted yet)
//    //  fileType = 6 -> in queue, downloading, started
//    //  fileType = 7 -> in queue, downloading, not started
//    //  fileType = 8 -> in queue, uploading, started
//    //  fileType = 9 -> in queue, uploading, not started
//
//    public String getFileName() {
//        return fileName;
//    }
//
//    public String getFilePath() {
//        return filePath;
//    }
//
//    public int getFileType() {
//        return fileType;
//    }
//
//    public LocalDateTime getTime() {
//        return time;
//    }
//
//    public FileType() { }
//
//    public FileType(int fileType, String fileName, String filePath, LocalDateTime time) {
//        this.fileName = fileName;
//        this.filePath = filePath;
//        this.fileType = fileType;
//        this.time = time;
//        this.owner = -1;
//    }
//
//    public FileType(int fileType, String fileName, String filePath, LocalDateTime time, int owner) {
//        this.fileName = fileName;
//        this.filePath = filePath;
//        this.fileType = fileType;
//        this.time = time;
//        this.owner = owner;
//    }
//
//    public static JSONObject fileTypeToJson(FileType f){
//        JSONObject ret = new JSONObject();
//
//        ret.put("fileName", f.fileName);
//        ret.put("filePath", f.filePath);
//        ret.put("fileType", f.fileType);
//        ret.put("time", f.time);
//        ret.put("owner", f.owner);
//
//        return ret;
//    }
//
//    public static FileType jsonToFileType(JSONObject j){
//
//        return new FileType(
//                j.getInt("fileType"),
//                j.getString("fileName"),
//                j.getString("filePath"),
//                LocalDateTime.parse(j.getString("time")),
//                j.getInt("owner"));
//    }
//
//    @Override
//    public String toString() {
//        return fileName;
//    }
//
//    public void setFileType(int fileType) {
//        this.fileType = fileType;
//    }
//
//    public String getFullName(){
//        String accessType;
//        if(fileType < 3) accessType= "public";
//        else accessType = "private";
//        return String.valueOf(owner) + "_" + dtf.format(time) + "_" + accessType + "_" + fileName;
//    }
//
//    public static FileType isFile(String f){
//        try{
//
//            String[] s = f.split("_");
//
//            int owner = Integer.valueOf(s[0]);
//            String fileName = s[3];
//            LocalDateTime time = LocalDateTime.parse(s[1], dtf);
//            String filePath = "";
//            String accessType = s[2];
//
//            int fileType;
//            if(accessType.equals("public")) fileType = 0;
//            else fileType = 3;
//
//            return new FileType(fileType, fileName, filePath, time, owner);
//        }catch (Exception e){
//            return null;
//        }
//    }
//}
