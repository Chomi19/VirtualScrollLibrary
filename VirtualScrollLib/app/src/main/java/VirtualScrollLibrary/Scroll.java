package VirtualScrollLibrary;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.nio.charset.StandardCharsets;

public class Scroll {
    private int scrollID;
    private String scrollName;
    private int uploaderID;
    private byte[] contents;
    private int downloadCount;
    private int uploadCount;
    private OffsetDateTime uploadDate;
    private String uploaderName;

    public Scroll(String scrollName, int uploaderID, byte[] contents) {
        this.scrollID = 0;
        this.scrollName = scrollName;
        this.uploaderID = uploaderID;
        this.contents = contents;

    }

    public int getScrollID() { return scrollID; }
    public String getScrollName() { return scrollName; }
    public int getUploaderID() { return uploaderID; }
    public byte[] getContents() { return contents; }
    public int getDownloadCount() { return downloadCount; }
    public int getUploadCount() { return uploadCount; }
    public OffsetDateTime getUploadDate() { return uploadDate; }
    public String getUploaderName() { return uploaderName; }

    public void setScrollID(int scrollID) { this.scrollID = scrollID; }
    public void setScrollName(String scrollName) { this.scrollName = scrollName; }
    public void setUploaderID(int uploaderID) { this.uploaderID = uploaderID; }
    public void setContents(byte[] contents) { this.contents = contents; }
    public void setDownloadCount(int downloadCount) { this.downloadCount = downloadCount; }
    public void setUploadCount(int uploadCount) { this.uploadCount = uploadCount; }
    public void setUploadDate(OffsetDateTime uploadDate) { this.uploadDate = uploadDate; }
    public void setUploaderName(String uploaderName) { this.uploaderName = uploaderName; }
    
    @Override
    public String toString() {
    	String contentStr = new String(contents, StandardCharsets.UTF_8);
        return 
    			"\n Scroll Id: " + scrollID + "\n" + " Name: " + scrollName + "\n" 
        + " Uploader Id: " + uploaderID + "\n" + " Content: " + contentStr + "\n";
    }

}