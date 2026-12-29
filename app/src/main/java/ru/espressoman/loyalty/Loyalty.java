package ru.espressoman.loyalty;
public final class Loyalty {
    private Loyalty() {}
    public static long earn(long paidKopecks) {
        if(paidKopecks<0) throw new IllegalArgumentException();
        return (paidKopecks/2000 + (paidKopecks%2000==0?0:1))*100;
    }
    public static long limit(long total,long balance) {
        if(total<0) throw new IllegalArgumentException();
        return Math.min(total/200,Math.max(0,balance)/100)*100;
    }
    public static long sale(long total,long spent,long localBalance) {
        if(spent<0 || spent%100!=0 || spent>limit(total,localBalance)) throw new IllegalArgumentException();
        return spent==0?earn(total):-spent;
    }
    public static long merge(long balance,long confirmedDelta) {return Math.addExact(balance,confirmedDelta);}
    public static long fullRefund(long originalDelta) {return Math.negateExact(originalDelta);}
}
