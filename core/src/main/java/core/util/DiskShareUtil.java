package core.util;

import com.hierynomus.msdtyp.AccessMask;
import com.hierynomus.msfscc.FileAttributes;
import com.hierynomus.mssmb2.SMB2CreateDisposition;
import com.hierynomus.mssmb2.SMB2CreateOptions;
import com.hierynomus.mssmb2.SMB2ShareAccess;
import com.hierynomus.smbj.SMBClient;
import com.hierynomus.smbj.SmbConfig;
import com.hierynomus.smbj.auth.AuthenticationContext;
import com.hierynomus.smbj.connection.Connection;
import com.hierynomus.smbj.session.Session;
import com.hierynomus.smbj.share.DiskShare;
import com.hierynomus.smbj.share.File;
import jcifs.smb.NtlmPasswordAuthentication;
import jcifs.smb.SmbException;
import jcifs.smb.SmbFile;
import jcifs.smb.SmbFileOutputStream;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.OutputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 共享文件夹操作工具
 *
 * @author zhong.yaokang
 */
public class DiskShareUtil {

    /**
     * 上传文件
     *
     * @param hostname      主机名
     * @param username      用户名
     * @param password      密码
     * @param domain        域
     * @param folderName    共享文件夹，多个文件夹必须以/间隔，如leidiao_data/laser1
     * @param localFilePath 待上传文件地址
     */
    public void uploadFile(String hostname, String username, String password, String domain, String folderName, String localFilePath) {
        java.io.File localFile = new java.io.File(localFilePath);
        if (!localFile.exists())
            throw new RuntimeException(String.format("文件[%s]不存在", localFilePath));

        SmbConfig config = SmbConfig.builder()
                .withTimeout(120, TimeUnit.SECONDS) // Timeout sets Read, Write, and Transact timeouts (default is 60 seconds)
                .withSoTimeout(180, TimeUnit.SECONDS) // Socket Timeout (default is 0 seconds, blocks forever)
                .build();
        folderName = folderName.replace("\\", "/");
        while (folderName.substring(0, 1).equals("/")) {
            folderName = folderName.substring(1);
        }
        while (folderName.substring(folderName.length() - 1, folderName.length()).equals("/")) {
            folderName = folderName.substring(0, folderName.length() - 1);
        }
        SMBClient client = new SMBClient(config);
        try (Connection connection = client.connect(hostname)) {
            AuthenticationContext ac = new AuthenticationContext(username, password.toCharArray(), domain);
            Session session = connection.authenticate(ac);

            try (DiskShare share = (DiskShare) session.connectShare(folderName.split("/")[0])) {
                System.out.println("connect smbj success");
                Set<AccessMask> accessMasks = new HashSet<>();
                accessMasks.add(AccessMask.FILE_ADD_FILE);
                Set<FileAttributes> attributes = new HashSet<>();
                attributes.add(FileAttributes.FILE_ATTRIBUTE_NORMAL);
                Set<SMB2ShareAccess> smb2ShareAccesses = new HashSet<>();
                smb2ShareAccesses.add(SMB2ShareAccess.FILE_SHARE_WRITE);
                Set<SMB2CreateOptions> smb2CreateOptions = new HashSet<>();
                smb2CreateOptions.add(SMB2CreateOptions.FILE_RANDOM_ACCESS);

                File openFile = share.openFile(folderName.replace(folderName.split("/")[0], "") + "/" + localFile.getName(), accessMasks, attributes, smb2ShareAccesses, SMB2CreateDisposition.FILE_OVERWRITE_IF, smb2CreateOptions);
                OutputStream oStream = openFile.getOutputStream();
                BufferedInputStream in = new BufferedInputStream(new FileInputStream(localFilePath));

                byte[] buffer = new byte[1024];
                int len = 0; //Read length
                while ((len = in.read(buffer, 0, buffer.length)) != -1) {
                    oStream.write(buffer, 0, len);
                }
                oStream.flush();
                oStream.close();
                System.out.println("open file");

            } catch (Exception e) {
                System.out.println("err1");
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.out.println("connect smbj fail");
            System.out.println(e.getMessage());

            System.out.println("try to connect jcifs.... ");
            String url = "smb://" + username + ":" + password + "@" + hostname + "/" + folderName;
            try {
                SmbFile smbFile = new SmbFile(url);
                smbFile.connect();
                System.out.println("jcifs connect successful");
                java.io.File file = new java.io.File(localFilePath);
                try {
                    int flag = -1;
                    System.out.println(url + "/"
                            + file.getName());
                    SmbFileOutputStream smbOut = new SmbFileOutputStream(url + "/"
                            + file.getName(), false);
                    BufferedInputStream bf = new BufferedInputStream(new FileInputStream(file));
                    byte[] bt = new byte[1024];
                    int n = bf.read(bt);
                    while (n != -1) {
                        smbOut.write(bt, 0, n);
                        smbOut.flush();
                        n = bf.read(bt);
                    }
                    flag = 0;
                    System.out.println("文件传输结束...");
                } catch (SmbException smbException) {
                    e.printStackTrace();
                    System.out.println(smbException);
                }
            } catch (Exception smbException) {
                smbException.printStackTrace();
            }

        }
    }

    public void uploadFile(String hostname, String username, String password, String domain, String folderName, String fileName, byte[] content) {
        SmbConfig config = SmbConfig.builder()
                .withTimeout(120, TimeUnit.SECONDS) // Timeout sets Read, Write, and Transact timeouts (default is 60 seconds)
                .withSoTimeout(180, TimeUnit.SECONDS) // Socket Timeout (default is 0 seconds, blocks forever)
                .build();
        folderName = folderName.replace("\\", "/");
        while (folderName.substring(0, 1).equals("/")) {
            folderName = folderName.substring(1);
        }
        while (folderName.substring(folderName.length() - 1, folderName.length()).equals("/")) {
            folderName = folderName.substring(0, folderName.length() - 1);
        }
        SMBClient client = new SMBClient(config);
        try (Connection connection = client.connect(hostname)) {
            AuthenticationContext ac = new AuthenticationContext(username, password.toCharArray(), domain);
            Session session = connection.authenticate(ac);

            try (DiskShare share = (DiskShare) session.connectShare(folderName.split("/")[0])) {
                System.out.println("connect smbj success");
                Set<AccessMask> accessMasks = new HashSet<>();
                accessMasks.add(AccessMask.FILE_ADD_FILE);
                Set<FileAttributes> attributes = new HashSet<>();
                attributes.add(FileAttributes.FILE_ATTRIBUTE_NORMAL);
                Set<SMB2ShareAccess> smb2ShareAccesses = new HashSet<>();
                smb2ShareAccesses.add(SMB2ShareAccess.FILE_SHARE_WRITE);
                Set<SMB2CreateOptions> smb2CreateOptions = new HashSet<>();
                smb2CreateOptions.add(SMB2CreateOptions.FILE_RANDOM_ACCESS);

//                System.out.println(1234);
                File openFile = share.openFile(folderName.replace(folderName.split("/")[0], "") + "/" + fileName, accessMasks, attributes, smb2ShareAccesses, SMB2CreateDisposition.FILE_OVERWRITE_IF, smb2CreateOptions);
                OutputStream oStream = openFile.getOutputStream();

                int len = content.length; //Read length
                oStream.write(content, 0, len);
                oStream.flush();
                oStream.close();
                System.out.println("open file");

            } catch (Exception e) {
                System.out.println("err1");
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.out.println("connect smbj fail");
            System.out.println(e.getMessage());
            System.out.println("try to connect jcifs.... ");
            /**
             * 密码有特殊字符的时候无法连接，换种方式连接
             */
            //String url = "smb://" + username + ":" + password + "@" + hostname + "/" + folderName;
            String url = "smb://" + hostname + "/" + folderName;
            try {
                NtlmPasswordAuthentication auth = new NtlmPasswordAuthentication(hostname, username, password);
                SmbFile smbFile = new SmbFile(url,auth);
                //SmbFile smbFile = new SmbFile(url);
                smbFile.connect();
                System.out.println("jcifs connect successful");
                try {
                    int flag = -1;
                    System.out.println(url + "/" + fileName);
                    SmbFile localFile = new SmbFile(url + "/" + fileName,auth);
                    SmbFileOutputStream smbOut = new SmbFileOutputStream(localFile);
                    int n = content.length;
                    smbOut.write(content, 0, n);
                    smbOut.flush();

                    flag = 0;
                    System.out.println("文件传输结束...");
                } catch (SmbException smbException) {
                    e.printStackTrace();
                    System.out.println(smbException);
                }
            } catch (Exception smbException) {
                smbException.printStackTrace();
            }

        }
    }


    /**
     * 把一个文件转化为byte字节数组。
     *
     * @return
     */
    private static byte[] fileConvertToByteArray(java.io.File file) {
        byte[] data = null;

        try {
            FileInputStream fis = new FileInputStream(file);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();

            int len;
            byte[] buffer = new byte[1024];
            while ((len = fis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }

            data = baos.toByteArray();

            fis.close();
            baos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return data;
    }

    public static void main(String[] args) {
        new DiskShareUtil().uploadFile("10.12.5.178", "", "", "", "/leidiao_data/laser1/", "D:\\6DD765D5-4297-9C4E-6729-BBE4C134.png");
    }

//    public static void main(String[] args) {
//        String localFile = "D:\\6DD765D5-4297-9C4E-6729-BBE4C134.png"; // 本地要上传的文件
//
//        // 设置超时时间(可选)
//        SmbConfig config = SmbConfig.builder().withTimeout(120, TimeUnit.SECONDS)
//                .withTimeout(120, TimeUnit.SECONDS) // 超时设置读，写和Transact超时（默认为60秒）
//                .withSoTimeout(180, TimeUnit.SECONDS) // Socket超时（默认为0秒）
//                .build();
//
//        // 如果不设置超时时间	SMBClient client = new SMBClient();
//        SMBClient client = new SMBClient(config);
//
//        try {
//            Connection connection = client.connect("10.12.5.178");    // 如:123.123.123.123
//            AuthenticationContext ac = new AuthenticationContext("", "".toCharArray(), "");
//            Session session = connection.authenticate(ac);
//
//            // 连接共享文件夹
//            DiskShare share = (DiskShare) session.connectShare(SHARE_SRC_DIR);
//
//            String folder = SHARE_SRC_DIR;
//            String dstRoot = "要保存的本地文件夹路径";    // 如: D:/smd2/
//
//            for (FileIdBothDirectoryInformation f : share.list("laser1","*.png")) {
//                String filePath = folder + f.getFileName();
//                String dstPath = dstRoot + f.getFileName();
//
//                FileOutputStream fos = new FileOutputStream(dstPath);
//                BufferedOutputStream bos = new BufferedOutputStream(fos);
//
//                if (share.fileExists(filePath)) {
//                    System.out.println("正在下载文件:" + f.getFileName());
//
//                    File smbFileRead = share.openFile(filePath, EnumSet.of(AccessMask.GENERIC_READ), null, SMB2ShareAccess.ALL, SMB2CreateDisposition.FILE_OPEN, null);
//                    InputStream in = smbFileRead.getInputStream();
//                    byte[] buffer = new byte[4096];
//                    int len = 0;
//                    while ((len = in.read(buffer, 0, buffer.length)) != -1) {
//                        bos.write(buffer, 0, len);
//                    }
//
//                    bos.flush();
//                    bos.close();
//
//                    System.out.println("文件下载成功");
//                    System.out.println("==========================");
//                } else {
//                    System.out.println("文件不存在");
//                }
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        } finally {
//            if (client != null) {
//                client.close();
//            }
//        }
//    }
}