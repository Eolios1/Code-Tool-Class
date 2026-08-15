package core.util;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ServerUtil {

    /**
     * pingIP
     * @param ip
     * @return
     */
    public boolean ping(String ip){
        return ping(ip,null,null);
    }
    public boolean ping(String ip,Integer pt,Integer pw){
        boolean status=false;try {
            if(pt==null||pt.intValue()==0) pt=1;
            if(pw==null||pw.intValue()==0) pw=50;
            String cmd="ping "+ip+" -n "+pt+" -w "+pw+" ";
            Process pro = Runtime.getRuntime().exec(cmd);
            BufferedReader buf = new BufferedReader(new InputStreamReader(pro.getInputStream(), Charset.forName("GBK")));
            String rs = null;while ((rs = buf.readLine()) != null){
                if(rs!=null&&rs.trim().equals("")) continue;
                //System.out.println("ip【"+ip+"】rs【"+rs.trim()+"】");
                if(rs!=null&&rs.trim().indexOf("TTL")!=-1) return true;
            }
            //System.out.println("ip【"+ip+"】结果=\n"+sb.toString().trim()+"");
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }return status;
    }
}
