package com.utils;

import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import weaver.conn.RecordSet;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class FileUtils {
    private Logger logger = LoggerFactory.getLogger(this.getClass());

    public String getFileBase64(Map<String, String> maintable){
        String result = "";
        try {
            if (maintable.containsKey("fj") && StringUtils.isNotEmpty((String)maintable.get("fj"))) {
                RecordSet rs = new RecordSet();
                String fileID = (String)maintable.get("fj");
                logger.info("file-->{}", fileID);
                if (fileID.contains(",")) {
                    String[] s = fileID.split(",");
                    String[] var6 = s;

                    for(int var8 = 0; var8 < s.length; ++var8) {
                        String value = var6[var8];
                        String sql = "select filerealpath,b.IMAGEFILENAME from docimagefile a left JOIN imagefile b ON a.IMAGEFILEID=b.imagefileid WHERE docid='" + value + "' ";
                        logger.info("filesql-->{}", sql);
                        rs.execute(sql);

                        while(rs.next()) {
                            String filePath = rs.getString("filerealpath");
                            logger.info("附件上传-->{}", filePath);
                            unZipFiles(new File(filePath), "/usr/weaver/ecology/filesystem/zipfiles", rs.getString("IMAGEFILENAME"));


                            if (StringUtils.isNotEmpty(rs.getString("IMAGEFILENAME"))){
                                unZipFiles(new File(filePath), "/usr/weaver/ecology/filesystem/zipfiles", rs.getString("IMAGEFILENAME"));
                                logger.info("文件路径："+"/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME"));
                                RemoveEmptyRows.excute("/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME"));
                                result = Base64Utils.fileToBase64Str(new File("/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME")));
                            }
//                        if (StringUtils.isNotEmpty((String)this.jsonOb2.get("contractFileName")) && StringUtils.isNotEmpty(rs.getString("IMAGEFILENAME"))) {
//                            unZipFiles(new File(filePath), "/usr/weaver/ecology/filesystem/zipfiles", rs.getString("IMAGEFILENAME"));
//                            stringBuilder = new StringBuilder();
//                            stringBuilder.append(this.jsonOb2.getString("contractFileName")).append(",").append(rs.getString("IMAGEFILENAME"));
//                            this.jsonOb2.put("contractFileName", stringBuilder.toString());
//                            logger.info(this.jsonOb2.toJSONString());
//                            file.put(rs.getString("IMAGEFILENAME"), new File("/usr/weaver/ecology/filesystem/zipfiles" + rs.getString("IMAGEFILENAME")));
//                        }
//
//                        if (StringUtils.isNotEmpty(rs.getString("IMAGEFILENAME")) && StringUtils.isEmpty((String)this.jsonOb2.get("contractFileName"))) {
//                            unZipFiles(new File(filePath), "/usr/weaver/ecology/filesystem/zipfiles", rs.getString("IMAGEFILENAME"));
//                            stringBuilder = new StringBuilder();
//                            stringBuilder.append(rs.getString("IMAGEFILENAME"));
//                            file.put(rs.getString("IMAGEFILENAME"), new File("/oadata/files/zipfiles/" + rs.getString("IMAGEFILENAME")));
//                            this.jsonOb2.put("contractFileName", stringBuilder.toString());
//                        }
                        }
                    }
                } else {
                    String sql = "select filerealpath,b.IMAGEFILENAME from docimagefile a left JOIN imagefile b ON a.IMAGEFILEID=b.imagefileid WHERE docid='" + fileID + "' ";
                    logger.info("sql-->{}", sql);
                    rs.execute(sql);

                    String filePath;
                    for(; rs.next(); logger.info("附件上传-->{}", filePath)) {
                        filePath = rs.getString("filerealpath");
                        if (StringUtils.isNotEmpty(rs.getString("IMAGEFILENAME"))) {
                            unZipFiles(new File(filePath), "/usr/weaver/ecology/filesystem/zipfiles", rs.getString("IMAGEFILENAME"));
                            logger.info("文件路径："+"/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME"));
                            RemoveEmptyRows.excute("/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME"));
                            result = Base64Utils.fileToBase64Str(new File("/usr/weaver/ecology/filesystem/zipfiles/"+rs.getString("IMAGEFILENAME")));
//                        this.jsonOb2.put("contractFileName", rs.getString("IMAGEFILENAME"));
//                        file.put(rs.getString("IMAGEFILENAME"), new File("/usr/weaver/ecology/filesystem/zipfiles" + rs.getString("IMAGEFILENAME")));
//                        logger.info(this.jsonOb2.toJSONString());
                        }
                    }
                }
            }
        }catch (Exception e){
            logger.error("获取文件时错误"+e.toString());
        }

        return result;
    }

    public void unZipFiles(File zipFile, String descDir, String filename) {
        try {
            descDir = "/usr/weaver/ecology/filesystem/zipfiles";
            ZipFile zip = new ZipFile(zipFile, Charset.forName("GBK"));
            File pathFile = new File(descDir);
            if (!pathFile.exists()) {
                pathFile.mkdirs();
            }

            Enumeration entries = zip.entries();

            while(entries.hasMoreElements()) {
                ZipEntry entry = (ZipEntry)entries.nextElement();
                InputStream in = zip.getInputStream(entry);
                String outPath = (descDir + "/" + filename).replaceAll("\\*", "/");
                File file = new File(outPath.substring(0, outPath.lastIndexOf(47)));
                if (!file.exists()) {
                    file.mkdirs();
                }

                if (!(new File(outPath)).isDirectory()) {
                    FileOutputStream out = new FileOutputStream(outPath);
                    byte[] buf1 = new byte[1024];

                    int len;
                    while((len = in.read(buf1)) > 0) {
                        out.write(buf1, 0, len);
                    }

                    in.close();
                    out.close();
                    new File(descDir + filename);
                }
            }
        } catch (Exception var13) {
            logger.error("解压文件时出错" + var13.getMessage());
        }

    }
}
