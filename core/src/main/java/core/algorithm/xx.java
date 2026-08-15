package core.algorithm;

import java.io.BufferedInputStream;
import java.util.concurrent.DelayQueue;

public class xx {
    static public int findKthNumber (int k) {
        // write code here
        if(k<4)return k==1?3:k==2?5:7;
        int[] d = new int[k+1];
        d[1] = 3;d[2] = 5;d[3] = 7;
        //d[i] = min(d[j]*3/5/7 > d[i-1])
        for (int i = 4; i <= k; i++) {
            int j = i-1,min = Integer.MAX_VALUE;
            while (j>=1&&d[j]*7>=d[i-1]){
                if(d[j]*3>d[i-1]){
                    min = Math.min(min,d[j]*3);
                }else if(d[j]*5>d[i-1]){
                    min = Math.min(min,d[j]*5);
                }else if(d[j]*7>d[i-1]){
                    min = Math.min(min,d[j]*7);
                }
                j--;
            }
            d[i] = min;
        }

        return d[k];
    }

    static public int nthUglyNumber(int n) {
        if(n<6)return n==1?1:n==2?2:n==3?3:n==4?4:5;
        long[] d = new long[n+1];
        d[1] = 1;d[2] = 2;d[3] = 3;d[4]=4;d[5] = 5;
        //d[i] = min(d[j]*3/5/7 > d[i-1])
        for (int i = 6; i <= n; i++) {
            int j = i-1;long min = Long.MAX_VALUE;
            while (j>=1&&d[j]*5>=d[i-1]){
                if(d[j]*2>d[i-1]){
                    min = Math.min(min,d[j]*2);
                } if(d[j]*3>d[i-1]){
                    min = Math.min(min,d[j]*3);
                } if(d[j]*5>d[i-1]){
                    min = Math.min(min,d[j]*5);
                }
                j--;
            }
            int g = 0;
            d[i] = min;
        }
        BufferedInputStream in;
        in.read()
        return (int)d[n];
    }

    public static void main(String[] args) {
        System.out.println(nthUglyNumber(1407));
        System.out.println(nthUglyNumber(1600));
        System.out.println(findKthNumber(5));
        System.out.println(findKthNumber(1000));
    }
}
