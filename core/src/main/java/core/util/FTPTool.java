package core.util;

import core.ex.ApiException;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPFile;
import org.apache.commons.net.ftp.FTPReply;

import java.io.*;
import java.util.Arrays;

public class FTPTool {
    public static void main(String[] args) {
        if (upLoadFromProduction("192.168.1.190", 21, "zhangbo", "enss5129.", "admin/中文测试/ASD", "测试.txt", "D:/上传文件新建数据库.txt")) {

            System.out.println("success");
        } else {
            System.out.println("error");

        }
    }



    /**
     * 将本地文件上传到FTP服务器上 *
     */
    public static boolean upLoadFromProduction(String url,// FTP服务器hostname
                                               int port,// FTP服务器端口
                                               String username, // FTP登录账号
                                               String password, // FTP登录密码
                                               String path, // FTP服务器保存目录
                                               String filename, // 上传到FTP服务器上的文件名
                                               String originFileName  // 输入流文件名
    ) {
        FileInputStream in;
        try {
            in = new FileInputStream(new File(originFileName));
            uploadFile(url, port, username, password, path, filename, in);
            return true;
        } catch (FileNotFoundException e) {

            e.printStackTrace();
            return false;
        }
    }

    /**
     * Description: 向FTP服务器上传文件
     *
     * @param url      FTP服务器hostname
     * @param port     FTP服务器端口
     * @param username FTP登录账号
     * @param password FTP登录密码
     * @param path     FTP服务器保存目录
     * @param filename 上传到FTP服务器上的文件名
     * @param input    输入流
     * @return 成功返回true，否则返回false *
     * @Version 1.0
     */
    public static void uploadFile(String url,// FTP服务器hostname
                                  int port,// FTP服务器端口
                                  String username, // FTP登录账号
                                  String password, // FTP登录密码
                                  String path, // FTP服务器保存目录
                                  String filename, // 上传到FTP服务器上的文件名
                                  InputStream input   // 输入流
    ) {
        uploadFile(url, port, username, password, path, filename, input, true);
    }

    /**
     * Description: 向FTP服务器上传文件
     *
     * @param url      FTP服务器hostname
     * @param port     FTP服务器端口
     * @param username FTP登录账号
     * @param password FTP登录密码
     * @param path     FTP服务器保存目录
     * @param filename 上传到FTP服务器上的文件名
     * @param input    输入流
     * @return 成功返回true，否则返回false *
     * @Version 1.0
     */
    public static void uploadFile(String url,// FTP服务器hostname
                                  int port,// FTP服务器端口
                                  String username, // FTP登录账号
                                  String password, // FTP登录密码
                                  String path, // FTP服务器保存目录
                                  String filename, // 上传到FTP服务器上的文件名
                                  InputStream input,   // 输入流
                                  Boolean passive //是否被动

    ) {
        FTPClient ftp = new FTPClient();
        ftp.setControlEncoding("GBK");
        try {
            int reply;
            if(port > 0){
                ftp.connect(url,port);// 连接FTP服务器
            }else{
                ftp.connect(url);// 连接FTP服务器
            }
            // 如果采用默认端口，可以使用ftp.connect(url)的方式直接连接FTP服务器
            ftp.login(username, password);// 登录
            reply = ftp.getReplyCode();
            if (!FTPReply.isPositiveCompletion(reply)) {
                ftp.disconnect();
                String errorMessage = "连接FTP SERVER失败，SERVER IP[" + url + "], USER NAME[" + username + "], Ftp response:" + ftp.getReplyString();
                throw new ApiException(SV.CommonEC, errorMessage);
            }
            ftp.setFileType(FTPClient.BINARY_FILE_TYPE);
            if (passive == null || passive)
                ftp.enterLocalPassiveMode();
            else
                ftp.enterLocalActiveMode();
            //判断ftp服务器目录是否存在
//            System.out.println(path);
            if (!existFile(ftp,path)) {
//                System.out.println("目录不存在");
                createDirectory(ftp, path);
            }
            ftp.changeWorkingDirectory(path);

            ftp.storeFile(filename, input);
//            input.close();
            ftp.logout();
        } catch (IOException e) {
            throw new ApiException(SV.CommonEC, "FTP拷贝文件异常:" + e.getMessage());
        } finally {
            if (ftp.isConnected()) {
                try {
                    ftp.disconnect();
                } catch (IOException ioe) {
                }
            }
        }
    }

    //创建目录
    public static boolean makeDirectory(FTPClient ftp, String dir) {
        boolean flag = true;
        try {
            flag = ftp.makeDirectory(dir);
            if (flag) {
                System.out.println("创建文件夹" + dir + " 成功！");
            } else {
                System.out.println("创建文件夹" + dir + " 失败！");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return flag;
    }

    //改变目录路径
    public static boolean changeWorkingDirectory(FTPClient ftp, String directory) {
        boolean flag = true;
        try {
            flag = ftp.changeWorkingDirectory(directory);
            if (flag) {

                System.out.println("进入文件夹" + directory + " 成功！");
            } else {
                System.out.println("进入文件夹" + directory + " 失败！");

            }
        } catch (IOException ioe) {
            ioe.printStackTrace();
        }
        return flag;
    }

    //创建多层目录文件，如果有ftp服务器已存在该文件，则不创建，如果无，则创建
    public static boolean createDirectory(FTPClient ftp, String remote) throws IOException {
        boolean success = true;
        String directory = remote + "/";
//        String directory = remote.substring(0, remote.lastIndexOf("/") + 1);
        // 如果远程目录不存在，则递归创建远程服务器目录
        if (!directory.equalsIgnoreCase("/") && !changeWorkingDirectory(ftp, new String(directory))) {
            int start = 0;
            int end = 0;
            if (directory.startsWith("/")) {
                start = 1;
            } else {
                start = 0;
            }
            end = directory.indexOf("/", start);
            String path = "";
            String paths = "";
            while (true) {
                String subDirectory = remote.substring(start, end);
                path = path + "/" + subDirectory;
                if (!existFile(ftp, path)) {
                    if (makeDirectory(ftp,subDirectory)) {
                        changeWorkingDirectory(ftp,subDirectory);
                    } else {
                        System.out.println("创建目录[" + subDirectory + "]失败");
                        changeWorkingDirectory(ftp,subDirectory);
                    }
                } else {
                    changeWorkingDirectory(ftp,subDirectory);
                }

                paths = paths + "/" + subDirectory;
                start = end + 1;
                end = directory.indexOf("/", start);
                // 检查所有目录是否创建完毕
                if (end <= start) {
                    break;
                }
            }
        }
        return success;
    }

    //判断ftp服务器文件是否存在
    public static boolean existFile(FTPClient ftp,String path) throws IOException {
        FTPFile[] ftpFileArr = ftp.listDirectories();
        if (ftpFileArr == null) return false;
        return Arrays.stream(ftpFileArr).filter(it -> it.isDirectory() && StringUtils.equals(it.getName(), path))
                .findFirst().map(it -> true).orElse(false);
    }


    /**
     * InputStream转 File类型
     * @param ins
     * @param file
     */
    public static void inputStreamToFile(InputStream ins, File file) {
        try {
            OutputStream os = new FileOutputStream(file);
            int bytesRead = 0;
            byte[] buffer = new byte[8192];
            while ((bytesRead = ins.read(buffer, 0, 8192)) != -1) {
                os.write(buffer, 0, bytesRead);
            }
            os.close();
            ins.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}