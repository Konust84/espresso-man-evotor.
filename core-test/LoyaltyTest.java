public class LoyaltyTest {
 static int n=0;
 static void eq(long a,long b){n++;if(a!=b)throw new AssertionError(a+" != "+b);}
 static void invalid(Runnable r){n++;try{r.run();}catch(IllegalArgumentException e){return;}throw new AssertionError();}
 public static void main(String[] args){
 eq(Loyalty.earn(35000),1800);eq(Loyalty.earn(30000),1500);eq(Loyalty.earn(1),100);eq(Loyalty.earn(0),0);eq(Loyalty.earn(2001),200);eq(Loyalty.limit(35000,24700),17500);eq(Loyalty.limit(1999,5000),900);eq(Loyalty.limit(35000,-100),0);eq(Loyalty.limit(35000,1050),1000);eq(Loyalty.sale(35000,17500,24700),-17500);eq(Loyalty.sale(35000,0,-100),1800);eq(Loyalty.merge(Loyalty.merge(20000,-15000),-15000),-10000);eq(Loyalty.fullRefund(1800),-1800);eq(Loyalty.fullRefund(-17500),17500);invalid(()->Loyalty.sale(35000,17600,24700));invalid(()->Loyalty.sale(35000,101,24700));invalid(()->Loyalty.sale(35000,100,0));invalid(()->Loyalty.earn(-1));System.out.println(n+" checks passed");
 }
}
