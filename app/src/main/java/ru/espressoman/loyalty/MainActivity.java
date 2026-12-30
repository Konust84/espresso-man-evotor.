package ru.espressoman.loyalty;
import android.app.*;import android.os.*;import android.widget.*;import android.view.View;import android.content.*;import android.graphics.Bitmap;import java.math.BigDecimal;import java.util.UUID;import org.json.*;import com.google.zxing.*;import com.google.zxing.integration.android.*;
public class MainActivity extends Activity {
 EditText guest,amount,spent,receipt; TextView result; ImageView qr; SharedPreferences db; android.database.sqlite.SQLiteDatabase sql; LinearLayout l;
 static final int CREAM=0xfff5f0e7, COFFEE=0xff382c23, SAND=0xffe6d9c8, INK=0xff30251d, MUTED=0xff605246;
 TextView balanceView,guestView,earnedView,payView; LinearLayout qrPanel,settingsPanel; ScrollView scroll;
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 android.graphics.drawable.GradientDrawable bg(int color,int radius){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
 LinearLayout column(){LinearLayout x=new LinearLayout(this);x.setOrientation(1);return x;}
 TextView text(String value,int size,int color){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);return t;}
 void add(LinearLayout parent,View v,int height,int margin){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,height<0?height:dp(height));p.bottomMargin=dp(margin);parent.addView(v,p);}
 Button action(String title,boolean primary,View.OnClickListener listener){Button b=new Button(this);b.setText(title);b.setAllCaps(false);b.setTextSize(14);b.setTextColor(primary?0xffffffff:INK);b.setBackground(bg(primary?COFFEE:SAND,12));b.setMinHeight(dp(48));b.setPadding(dp(8),dp(8),dp(8),dp(8));b.setOnClickListener(listener);return b;}
 void pair(LinearLayout parent,Button a,Button b){LinearLayout row=new LinearLayout(this);LinearLayout.LayoutParams x=new LinearLayout.LayoutParams(0,dp(54),1);x.rightMargin=dp(6);row.addView(a,x);row.addView(b,new LinearLayout.LayoutParams(0,dp(54),1));add(parent,row,-2,10);}
 public void onCreate(Bundle b){super.onCreate(b);db=getSharedPreferences("ledger_v2",0);sql=openOrCreateDatabase("ledger_v3",0,null);sql.execSQL("CREATE TABLE IF NOT EXISTS events (seq INTEGER PRIMARY KEY AUTOINCREMENT, payload TEXT NOT NULL)");migrate();getWindow().setStatusBarColor(COFFEE);getWindow().setNavigationBarColor(COFFEE);
 LinearLayout root=column();root.setBackgroundColor(CREAM);scroll=new ScrollView(this);scroll.setFillViewport(true);l=column();l.setPadding(dp(16),dp(12),dp(16),dp(12));scroll.addView(l);root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));setContentView(root);
 TextView brand=text("espresso man",30,INK);brand.setGravity(17);add(l,brand,-2,2);TextView subtitle=text("СИСТЕМА ЛОЯЛЬНОСТИ · 5%",11,MUTED);subtitle.setGravity(17);add(l,subtitle,-2,14);
 LinearLayout card=column();card.setBackground(bg(COFFEE,16));card.setPadding(dp(16),dp(12),dp(16),dp(12));card.addView(text("Баланс гостя",13,0xffd5c6b4));balanceView=text("— ₽",36,0xffffffff);card.addView(balanceView);guestView=text("Выберите гостя · локальный режим",12,0xffd5c6b4);card.addView(guestView);add(l,card,-2,12);
 pair(l,action("Сканировать QR",false,v->startActivityForResult(new Intent(this,ScannerActivity.class),202)),action("Новый гость",false,v->create()));
 add(l,text("Сумма покупки, ₽",13,MUTED),-2,3);amount=field("0",true);add(l,text("Списать бонусы, ₽",13,MUTED),-2,3);spent=field("0",true);spent.setText("0");receipt=field("Уникальный номер чека",false);
 earnedView=text("Будет начислено: —",15,0xff38734b);add(l,earnedView,-2,5);payView=text("К оплате: —",22,INK);add(l,payView,-2,10);add(l,action("Подтвердить покупку",true,v->calculate(true)),-2,8);
 result=text("",14,INK);result.setTextIsSelectable(true);add(l,result,-2,8);
 qrPanel=column();guest=makeField("ID гостя",false);add(qrPanel,guest,-2,6);add(qrPanel,action("Показать QR и баланс",false,v->show()),-2,6);qr=new ImageView(this);qr.setScaleType(ImageView.ScaleType.FIT_CENTER);add(qrPanel,qr,180,6);add(qrPanel,action("Передать ID гостя",false,v->shareQr()),-2,6);add(l,qrPanel,-2,8);qrPanel.setVisibility(View.GONE);
 settingsPanel=column();add(settingsPanel,action("Отмена покупки (администратор)",false,v->admin()),-2,6);add(settingsPanel,text("Версия 0.4 · локальная база, без синхронизации",12,MUTED),-2,6);add(l,settingsPanel,-2,0);settingsPanel.setVisibility(View.GONE);
 LinearLayout nav=new LinearLayout(this);nav.setPadding(dp(4),dp(4),dp(4),dp(4));String[] names={"Главная","QR-код","История","Настройки"};for(int i=0;i<names.length;i++){final int tab=i;Button item=action(names[i],false,v->navigate(tab));item.setTextSize(11);nav.addView(item,new LinearLayout.LayoutParams(0,dp(48),1));}root.addView(nav);
 android.text.TextWatcher watcher=new android.text.TextWatcher(){public void beforeTextChanged(CharSequence s,int a,int c,int f){}public void onTextChanged(CharSequence s,int a,int before,int count){preview();}public void afterTextChanged(android.text.Editable e){}};amount.addTextChangedListener(watcher);spent.addTextChangedListener(watcher);guest.addTextChangedListener(watcher);preview();}
 void navigate(int tab){qrPanel.setVisibility(tab==1?View.VISIBLE:View.GONE);settingsPanel.setVisibility(tab==3?View.VISIBLE:View.GONE);if(tab==0)scroll.smoothScrollTo(0,0);else{if(tab==2)history();if(tab==1&&!guest.getText().toString().isEmpty())show();scroll.post(()->scroll.fullScroll(View.FOCUS_DOWN));}}
 EditText makeField(String h,boolean n){EditText e=new EditText(this);e.setHint(h);e.setSingleLine(true);e.setTextColor(INK);e.setHintTextColor(MUTED);e.setTextSize(16);e.setPadding(dp(12),dp(8),dp(12),dp(8));e.setBackground(bg(0xfffffcf7,10));if(n)e.setInputType(8194);return e;}
 EditText field(String h,boolean n){EditText e=makeField(h,n);add(l,e,48,8);return e;}
 String rub(long k){return java.text.NumberFormat.getNumberInstance(new java.util.Locale("ru","RU")).format(k/100.0)+" ₽";}
 void preview(){if(guest==null||earnedView==null)return;long b;try{String g=id();b=balance(g,events());balanceView.setText(rub(b));guestView.setText("Гость "+g.substring(0,8)+" · локально");}catch(Exception e){balanceView.setText("— ₽");guestView.setText("Выберите гостя · локальный режим");earnedView.setText("Будет начислено: —");payView.setText("К оплате: —");return;}try{long p=money(amount),s=money(spent);if(p<=0||p>100000000)throw new Exception();long delta=Loyalty.sale(p,s,b);earnedView.setText("Будет начислено: +"+rub(s==0?delta:0));payView.setText("К оплате: "+rub(p-s));}catch(Exception e){earnedView.setText("Проверьте сумму и лимит списания");payView.setText("К оплате: —");}}
 String id(){return UUID.fromString(guest.getText().toString().trim()).toString();}
 long money(EditText e){return new BigDecimal(e.getText().toString().replace(',','.')).movePointRight(2).longValueExact();}
 void migrate(){if(db.getBoolean("migrated_v3",false))return;sql.beginTransaction();try{try(android.database.Cursor c=sql.rawQuery("SELECT COUNT(*) FROM events",null)){c.moveToFirst();if(c.getLong(0)==0){JSONArray a=new JSONArray(db.getString("events","[]"));for(int i=0;i<a.length();i++)append(a.getJSONObject(i));}}sql.setTransactionSuccessful();}catch(Exception e){throw new IllegalStateException("Migration failed",e);}finally{sql.endTransaction();}db.edit().putBoolean("migrated_v3",true).commit();}
 JSONArray events() throws Exception{JSONArray a=new JSONArray();try(android.database.Cursor c=sql.rawQuery("SELECT payload FROM events ORDER BY seq",null)){while(c.moveToNext())a.put(new JSONObject(c.getString(0)));}return a;}
 long balance(String g,JSONArray a)throws Exception{long b=0;for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(g.equals(x.getString("guest")))b=Math.addExact(b,x.getLong("delta"));}return b;}
 void append(JSONObject x)throws Exception{ContentValues v=new ContentValues();v.put("payload",x.toString());sql.insertOrThrow("events",null,v);}
 void shareQr(){try{String g=id();Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,g);startActivity(Intent.createChooser(i,"Код гостя"));}catch(Exception e){result.setText("Сначала выберите гостя");}}
 void admin(){EditText pin=new EditText(this);pin.setInputType(129);boolean setup=!db.contains("admin_hash");new AlertDialog.Builder(this).setTitle(setup?"Создайте пароль администратора (от 8 символов)":"Пароль администратора").setView(pin).setNegativeButton("Отмена",null).setPositiveButton("Далее",(d,w)->{try{String value=pin.getText().toString();if(value.length()<8)throw new Exception("Минимум 8 символов");String salt=db.getString("admin_salt",UUID.randomUUID().toString());javax.crypto.SecretKeyFactory f=javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");String hash=android.util.Base64.encodeToString(f.generateSecret(new javax.crypto.spec.PBEKeySpec(value.toCharArray(),salt.getBytes("UTF-8"),120000,256)).getEncoded(),2);if(setup){if(!db.edit().putString("admin_salt",salt).putString("admin_hash",hash).commit())throw new Exception("Ошибка сохранения");}else if(!hash.equals(db.getString("admin_hash","")))throw new Exception("Неверный пароль");refundDialog();}catch(Exception e){result.setText(e.getMessage());}}).show();}
 void refundDialog(){EditText r=new EditText(this);r.setHint("Номер исходного чека");new AlertDialog.Builder(this).setTitle("Полная отмена покупки").setView(r).setNegativeButton("Нет",null).setPositiveButton("Отменить покупку",(d,w)->{try{String g=id(),ref=r.getText().toString().trim();JSONArray a=events();JSONObject sale=null;for(int i=0;i<a.length();i++){JSONObject x=a.getJSONObject(i);if(ref.equals(x.optString("originalReceipt")))throw new Exception("Уже отменено");if(g.equals(x.optString("guest"))&&ref.equals(x.optString("receipt"))&&"sale".equals(x.optString("kind")))sale=x;}if(sale==null)throw new Exception("Чек не найден");append(new JSONObject().put("guest",g).put("kind","refund").put("originalReceipt",ref).put("receipt","refund-"+UUID.randomUUID()).put("delta",Loyalty.fullRefund(sale.getLong("delta"))).put("time",System.currentTimeMillis()));show();}catch(Exception e){result.setText(e.getMessage());}}).show();}
 void create(){try{String g=UUID.randomUUID().toString();append(new JSONObject().put("guest",g).put("delta",0).put("kind","create").put("time",System.currentTimeMillis()));guest.setText(g);show();navigate(1);}catch(Exception e){result.setText("Ошибка создания");}}
 void show(){try{String g=id();com.google.zxing.common.BitMatrix m=new MultiFormatWriter().encode(g,BarcodeFormat.QR_CODE,240,240);Bitmap b=Bitmap.createBitmap(240,240,Bitmap.Config.ARGB_8888);for(int y=0;y<240;y++)for(int x=0;x<240;x++)b.setPixel(x,y,m.get(x,y)?0xff000000:0xffffffff);qr.setImageBitmap(b);preview();result.setText("Локальный баланс: "+balance(g,events())/100.0+" ₽");}catch(Exception e){result.setText("Некорректный ID");}}
 protected void onActivityResult(int r,int c,Intent d){
    super.onActivityResult(r,c,d);
    if(r==202&&c==RESULT_OK&&d!=null){
        String value=d.getStringExtra("QR_RESULT");
        if(value!=null){
            guest.setText(value);
            show();
        }
    }
}
 void calculate(boolean save){try{String g=id(),r=receipt.getText().toString().trim();JSONArray a=events();long p=money(amount),s=money(spent),b=balance(g,a);if(p<=0||p>100000000||r.isEmpty())throw new Exception("Укажите сумму и номер чека");for(int i=0;i<a.length();i++)if(r.equals(a.getJSONObject(i).optString("receipt")))throw new Exception("Чек уже записан");long delta=Loyalty.sale(p,s,b);if(save){append(new JSONObject().put("guest",g).put("receipt",r).put("delta",delta).put("gross",p).put("spent",s).put("kind","sale").put("time",System.currentTimeMillis()));receipt.setText("");amount.setText("");spent.setText("0");preview();}result.setText((save?"Сохранено":"Расчёт")+"\nИзменение: "+delta/100.0+" ₽\nБаланс: "+(b+delta)/100.0+" ₽\nК оплате: "+(p-s)/100.0+" ₽");}catch(Exception e){result.setText("Ошибка: "+(e.getMessage()==null?"проверьте сумму и лимит":e.getMessage()));}}
 void history(){
    try{
        String g=guest.getText().toString().trim();
        if(!g.isEmpty()) g=id();
        JSONArray a=events();
        StringBuilder s=new StringBuilder();
        java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm:ss",new java.util.Locale("ru","RU"));
        for(int i=a.length()-1;i>=0;i--){
            JSONObject x=a.getJSONObject(i);
            if(g.isEmpty()||g.equals(x.optString("guest"))){
                String kind=x.optString("kind");
                String name="sale".equals(kind)?"Покупка":"refund".equals(kind)?"Возврат":"create".equals(kind)?"Новый гость":"Операция";
                s.append(fmt.format(new java.util.Date(x.getLong("time"))))
                 .append(" | ").append(name)
                 .append(" | ").append(x.optString("receipt"))
                 .append(" | ").append(rub(x.getLong("delta")))
                 .append("\n");
            }
        }
        result.setText(s.length()==0?"Нет операций":s.toString());
    }catch(Exception e){
        result.setText("Ошибка истории: "+e.getMessage());
    }
}
}
