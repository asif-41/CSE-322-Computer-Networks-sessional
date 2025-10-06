import java.io.File;
import java.util.ArrayList;

public class FileDetails {

    private int fileId;
    private String owner;
    private String fileName;
    private long fileSize;
    private int accessType;
    private int reqId;

    private static ArrayList fileIds = new ArrayList<Integer>();

    public FileDetails(String owner, String fileName, long fileSize, int accessType, int reqId) {
        this.owner = owner;
        this.fileName = fileName;
        this.fileSize = fileSize;
        this.accessType = accessType;
        this.reqId = reqId;

        fileId = getNewFileId();
        fileIds.add(fileId);
    }

    private int getNewFileId(){
        int ret = -1;
        for(int i=0; i<fileIds.size(); i++){
            int k = (int) fileIds.get(i);
            if(k != i){
                ret = k;
                break;
            }
        }

        if(ret == -1) ret = fileIds.size();
        return ret;
    }

    public String getPath(){
        String path = "./" + owner;
        if(accessType == 1) path += "/Public/";
        else path += "/Private/";
        path += fileName;
        return path;
    }

    public void discardFile(){
        String path = getPath();

        File f = new File(path);
        if(f.exists()) f.delete();

        fileIds.remove(fileId);
    }

    public int getFileId() {
        return fileId;
    }

    public void setFileId(int fileId) {
        this.fileId = fileId;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public int getAccessType() {
        return accessType;
    }

    public void setAccessType(int accessType) {
        this.accessType = accessType;
    }

    public int getReqId() {
        return reqId;
    }

    public void setReqId(int reqId) {
        this.reqId = reqId;
    }
}
