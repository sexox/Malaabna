package com.malabna.demo

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

data class Team(val id:Int,val name:String,val played:Int=0,val won:Int=0,val drawn:Int=0,val lost:Int=0,val gf:Int=0,val ga:Int=0) { val pts:Int get()=won*3+drawn }
data class Match(val id:Int,val home:String,val away:String,val hg:Int=-1,val ag:Int=-1,val date:String="قريباً")

class MainActivity:Activity() {
    private val bg=Color.rgb(7,17,27); private val surface=Color.rgb(17,31,44); private val green=Color.rgb(42,211,139); private val gold=Color.rgb(247,190,82); private val white=Color.rgb(245,248,250); private val muted=Color.rgb(151,169,184)
    private lateinit var content:LinearLayout; private lateinit var bottom:LinearLayout; private lateinit var prefs:android.content.SharedPreferences
    private val teams=mutableListOf<Team>(); private val matches=mutableListOf<Match>(); private var tab="الرئيسية"; private var admin=false

    override fun onCreate(savedInstanceState:Bundle?) { super.onCreate(savedInstanceState); window.statusBarColor=bg; window.navigationBarColor=bg; prefs=getSharedPreferences("malabna_local",MODE_PRIVATE); load(); if(teams.isEmpty()) seed(); shell(); render() }
    private fun dp(v:Int)= (v*resources.displayMetrics.density).toInt()
    private fun shape(c:Int,r:Int=18,stroke:Int=0)=GradientDrawable().apply { setColor(c); cornerRadius=dp(r).toFloat(); if(stroke!=0) setStroke(dp(1),stroke) }
    private fun txt(s:String,z:Int,c:Int=white,b:Boolean=false)=TextView(this).apply { text=s;textSize=z.toFloat();setTextColor(c);if(b)typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.RIGHT or Gravity.CENTER_VERTICAL;setPadding(0,dp(3),0,dp(3)) }
    private fun card()=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL;setPadding(dp(16),dp(14),dp(16),dp(14));background=shape(surface,20,Color.rgb(35,57,72));layoutDirection=View.LAYOUT_DIRECTION_RTL }
    private fun add(v:View,bottomMargin:Int=12) { val p=LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(bottomMargin);content.addView(v,p) }
    private fun button(s:String,c:Int=green,click:()->Unit)=TextView(this).apply { text=s;textSize=14f;typeface=Typeface.DEFAULT_BOLD;gravity=Gravity.CENTER;setTextColor(if(c==green||c==gold) Color.rgb(8,22,28) else white);background=shape(c,14);setPadding(dp(16),dp(12),dp(16),dp(12));setOnClickListener{click()} }

    private fun seed() {
        listOf("النجوم","الصقور","الأسود","الفرسان","الأبطال","النسور","الشباب","الشرطة","الزوراء","الطلبة","الكرخ","الميناء","النفط","الكهرباء","الحدود","القوة الجوية","السلام","الرافدين","الكرامة","الاتحاد","الوحدة","الأمل","النصر","الوفاء","الحرية","النهضة","الفيحاء","الفتح","اليرموك","الأنوار","البرق","العاصفة","النسيم","الغدير","الفجر","الفرات","دجلة","ميسان","العمارة","البصرة","بغداد","كربلاء","النجف","ديالى","الأنبار","نينوى","السماوة","الحلة","الكوت","الديوانية","الناصرية","تكريت","أربيل","دهوك","الموصل").forEachIndexed{i,n->teams.add(Team(i+1,n))}
        matches.addAll(listOf(Match(1,"النجوم","الصقور",2,1,"انتهت"),Match(2,"الأسود","الفرسان",1,1,"انتهت"),Match(3,"الأبطال","النسور",-1,-1,"اليوم • 6:00 م"),Match(4,"الشباب","الشرطة",-1,-1,"غداً • 5:00 م"),Match(5,"الزوراء","الطلبة",-1,-1,"الجمعة • 7:00 م")));save()
    }
    private fun load() { try { val a=JSONArray(prefs.getString("teams","[]"));for(i in 0 until a.length()){val o=a.getJSONObject(i);teams.add(Team(o.getInt("id"),o.getString("name"),o.optInt("played"),o.optInt("won"),o.optInt("drawn"),o.optInt("lost"),o.optInt("gf"),o.optInt("ga")))};val b=JSONArray(prefs.getString("matches","[]"));for(i in 0 until b.length()){val o=b.getJSONObject(i);matches.add(Match(o.getInt("id"),o.getString("home"),o.getString("away"),o.optInt("hg",-1),o.optInt("ag",-1),o.optString("date","قريباً")))}}catch(_:Exception){teams.clear();matches.clear()} }
    private fun save() { val a=JSONArray();teams.forEach{a.put(JSONObject().put("id",it.id).put("name",it.name).put("played",it.played).put("won",it.won).put("drawn",it.drawn).put("lost",it.lost).put("gf",it.gf).put("ga",it.ga))};val b=JSONArray();matches.forEach{b.put(JSONObject().put("id",it.id).put("home",it.home).put("away",it.away).put("hg",it.hg).put("ag",it.ag).put("date",it.date))};prefs.edit().putString("teams",a.toString()).putString("matches",b.toString()).apply() }

    private fun shell() {
        val root=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setBackgroundColor(bg)}
        val head=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_LTR;setPadding(dp(18),dp(15),dp(18),dp(14));setBackgroundColor(Color.rgb(11,24,36))}
        head.addView(TextView(this).apply{text="⚽";textSize=25f;gravity=Gravity.CENTER;setTextColor(green);background=shape(Color.rgb(24,54,57),16)},LinearLayout.LayoutParams(dp(48),dp(48)))
        val brand=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(11),0,0,0)}
        brand.addView(txt("MALABNA",19,white,true).apply{gravity=Gravity.LEFT});brand.addView(txt("مــلــعــبــنــا  •  إدارة بطولتك",11,muted).apply{gravity=Gravity.LEFT})
        head.addView(brand,LinearLayout.LayoutParams(0,-2,1f))
        head.addView(TextView(this).apply{text="نسخة تجريبية";textSize=10f;setTextColor(gold);gravity=Gravity.CENTER;background=shape(Color.rgb(54,45,29),30);setPadding(dp(10),dp(8),dp(10),dp(8))})
        root.addView(head)
        val scroll=ScrollView(this).apply{isVerticalScrollBarEnabled=false}
        content=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_RTL;setPadding(dp(16),dp(14),dp(16),dp(20))}
        scroll.addView(content);root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        bottom=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;setPadding(dp(4),dp(7),dp(4),dp(7));setBackgroundColor(Color.rgb(13,27,39))}
        root.addView(bottom,LinearLayout.LayoutParams(-1,dp(66)));setContentView(root)
    }
    private fun nav() {
        bottom.removeAllViews()
        listOf(Triple("الرئيسية","⌂",""),Triple("المباريات","▣",""),Triple("الترتيب","≡",""),Triple("الفرق","⚑",""),Triple("الهدافون","★",""),Triple("الإدارة","⚙","")).forEach{item->
            val cell=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setOnClickListener{if(item.first=="الإدارة"&&!admin)login() else {tab=item.first;render()}}}
            cell.addView(TextView(this).apply{text=item.second;textSize=19f;gravity=Gravity.CENTER;setTextColor(if(tab==item.first)green else muted)})
            cell.addView(TextView(this).apply{text=item.first;textSize=9f;gravity=Gravity.CENTER;setTextColor(if(tab==item.first)green else muted);typeface=if(tab==item.first)Typeface.DEFAULT_BOLD else Typeface.DEFAULT})
            bottom.addView(cell,LinearLayout.LayoutParams(0,-1,1f))
        }
    }
    private fun heading(t:String,sub:String?=null){val x=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(0,dp(8),0,dp(14))};x.addView(txt(t,22,white,true));if(sub!=null)x.addView(txt(sub,12,muted));content.addView(x)}
    private fun render(){content.removeAllViews();when(tab){"الرئيسية"->home();"المباريات"->matchesPage();"الترتيب"->standings();"الفرق"->teamsPage();"الهدافون"->scorers();"الإدارة"->adminPage()};nav()}
    private fun home(){
        heading("أهلاً بك في ملعبنا","كل تفاصيل البطولة في مكان واحد")
        val hero=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(18),dp(18),dp(18),dp(18));background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(20,83,69),Color.rgb(17,43,54))).apply{cornerRadius=dp(22).toFloat()}}
        hero.addView(txt("بطولتك تبدأ من هنا",20,white,true));hero.addView(txt("تابع المنافسة والنتائج وترتيب الفرق، بكل سهولة ومن دون إنترنت.",13,Color.rgb(211,230,224)))
        hero.addView(txt("● بيانات محلية على جهازك",11,Color.rgb(168,235,197)).apply{setPadding(0,dp(12),0,0)});add(hero,16)
        val stats=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;layoutDirection=View.LAYOUT_DIRECTION_LTR}
        stat(stats,"الفرق",teams.size.toString(),"⚑");stat(stats,"المباريات",matches.size.toString(),"▣");stat(stats,"انتهت",matches.count{it.hg>=0}.toString(),"✓");add(stats,18)
        section("المباريات الأخيرة","عرض الكل"){tab="المباريات";render()};matches.take(3).forEach{matchCard(it,false)}
        section("الوصول السريع",null,null)
        val quick=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL}
        quick.addView(button("جدول الترتيب",Color.rgb(42,65,78)){tab="الترتيب";render()},LinearLayout.LayoutParams(0,-2,1f).apply{marginEnd=dp(5)})
        quick.addView(button("قائمة الفرق",Color.rgb(42,65,78)){tab="الفرق";render()},LinearLayout.LayoutParams(0,-2,1f).apply{marginStart=dp(5)});add(quick,4)
    }
    private fun stat(p:LinearLayout,t:String,v:String,ic:String){val c=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;setPadding(dp(5),dp(10),dp(5),dp(10));background=shape(surface,16)};c.addView(txt(ic,17,green,true).apply{gravity=Gravity.CENTER});c.addView(txt(v,21,white,true).apply{gravity=Gravity.CENTER});c.addView(txt(t,11,muted).apply{gravity=Gravity.CENTER});p.addView(c,LinearLayout.LayoutParams(0,dp(100),1f).apply{marginStart=dp(4);marginEnd=dp(4)})}
    private fun section(t:String,a:String?,f:(()->Unit)?){val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_LTR;setPadding(0,dp(5),0,dp(10))};r.addView(txt(t,17,white,true),LinearLayout.LayoutParams(0,-2,1f));if(a!=null&&f!=null)r.addView(TextView(this).apply{text=a;textSize=12f;setTextColor(green);setOnClickListener{f()}});content.addView(r)}
    private fun matchCard(m:Match,editable:Boolean){
        val c=card();val top=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_LTR}
        top.addView(TextView(this).apply{text=if(m.hg>=0)"انتهت" else "قادمة";textSize=10f;setTextColor(if(m.hg>=0)green else gold);background=shape(if(m.hg>=0)Color.rgb(24,59,51) else Color.rgb(58,48,31),20);setPadding(dp(10),dp(6),dp(10),dp(6))})
        top.addView(View(this@MainActivity),LinearLayout.LayoutParams(0,1,1f));top.addView(txt(m.date,11,muted));c.addView(top)
        val row=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER;layoutDirection=View.LAYOUT_DIRECTION_LTR;setPadding(0,dp(14),0,dp(10))}
        row.addView(teamSide(m.home),LinearLayout.LayoutParams(0,-2,1f))
        row.addView(TextView(this).apply{text=if(m.hg>=0)"${m.hg} : ${m.ag}" else "VS";textSize=if(m.hg>=0)23f else 15f;typeface=Typeface.DEFAULT_BOLD;setTextColor(if(m.hg>=0)white else gold);gravity=Gravity.CENTER;background=shape(Color.rgb(30,48,61),14);setPadding(dp(12),dp(9),dp(12),dp(9))})
        row.addView(teamSide(m.away),LinearLayout.LayoutParams(0,-2,1f));c.addView(row)
        if(editable)c.addView(button(if(m.hg>=0)"تعديل النتيجة" else "إدخال النتيجة",Color.rgb(43,67,78)){score(m)})
        add(c)
    }
    private fun teamSide(n:String)=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;gravity=Gravity.CENTER;addView(TextView(this@MainActivity).apply{text="⚽";textSize=23f;gravity=Gravity.CENTER;setTextColor(green)});addView(TextView(this@MainActivity).apply{text=n;textSize=13f;gravity=Gravity.CENTER;setTextColor(white);typeface=Typeface.DEFAULT_BOLD;maxLines=1})}
    private fun matchesPage(){heading("المباريات والنتائج","جميع مواجهات البطولة");val c=card();c.addView(txt("مباريات منتهية: ${matches.count{it.hg>=0}}    •    قادمة: ${matches.count{it.hg<0}}",13,gold,true));add(c);matches.forEach{matchCard(it,admin)};if(admin)add(button("+ إضافة مباراة"){addMatch()})}
    private fun calc(t:Team):Team{var p=0;var w=0;var d=0;var l=0;var gf=0;var ga=0;matches.filter{it.hg>=0&&(it.home==t.name||it.away==t.name)}.forEach{m->val h=m.home==t.name;val a=if(h)m.hg else m.ag;val b=if(h)m.ag else m.hg;p++;gf+=a;ga+=b;if(a>b)w++ else if(a==b)d++ else l++};return t.copy(played=p,won=w,drawn=d,lost=l,gf=gf,ga=ga)}
    private fun standings(){
        heading("جدول الترتيب","النقاط تُحتسب تلقائياً من النتائج المسجلة")
        val rows=teams.map{calc(it)}.sortedWith(compareByDescending<Team>{it.pts}.thenByDescending{it.gf-it.ga}.thenByDescending{it.gf})
        val c=card();val h=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;layoutDirection=View.LAYOUT_DIRECTION_LTR}
        listOf("م","الفريق","لعب","فاز","تعادل","نقاط").forEachIndexed{i,s->h.addView(TextView(this).apply{text=s;textSize=10f;setTextColor(gold);gravity=Gravity.CENTER;typeface=Typeface.DEFAULT_BOLD},LinearLayout.LayoutParams(if(i==1)0 else dp(if(i==0)24 else 43),dp(34),if(i==1)1f else 0f))}
        c.addView(h)
        rows.forEachIndexed{i,t->val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;layoutDirection=View.LAYOUT_DIRECTION_LTR;gravity=Gravity.CENTER_VERTICAL;setPadding(0,dp(7),0,dp(7))};listOf((i+1).toString(),t.name,t.played.toString(),t.won.toString(),t.drawn.toString(),t.pts.toString()).forEachIndexed{j,v->r.addView(TextView(this).apply{text=v;textSize=if(j==1)12f else 11f;setTextColor(if(j==5)green else if(j==0&&i<3)gold else white);gravity=Gravity.CENTER;typeface=if(j==5||j==0)Typeface.DEFAULT_BOLD else Typeface.DEFAULT;maxLines=1},LinearLayout.LayoutParams(if(j==1)0 else dp(if(j==0)24 else 43),dp(34),if(j==1)1f else 0f))};c.addView(r)}
        add(c,4)
    }
    private fun teamsPage(){heading("الفرق المشاركة","${teams.size} فريقاً في البطولة");teams.forEachIndexed{i,t->val c=card();val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_LTR};r.addView(txt("⚽",24,green,true),LinearLayout.LayoutParams(dp(42),dp(42)));val info=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_RTL};info.addView(txt(t.name,15,white,true));val x=calc(t);info.addView(txt("${x.played} لعب  •  ${x.pts} نقطة",11,muted));r.addView(info,LinearLayout.LayoutParams(0,-2,1f));r.addView(txt("#${i+1}",12,gold,true));c.addView(r);if(admin)c.addView(button("حذف الفريق",Color.rgb(73,48,49)){teams.remove(t);save();render()});add(c,9)};if(admin)add(button("+ إضافة فريق"){addTeam()})}
    private fun scorers(){heading("قائمة الهدافين","أسماء وأرقام توضيحية للنسخة التجريبية");listOf("أحمد علي","محمد كريم","حيدر حسن","مصطفى سعد","علي جاسم").forEachIndexed{i,n->val c=card();val r=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;gravity=Gravity.CENTER_VERTICAL;layoutDirection=View.LAYOUT_DIRECTION_LTR};r.addView(txt(if(i==0)"🏆" else "⚽",22,gold,true),LinearLayout.LayoutParams(dp(42),dp(42)));r.addView(txt(n,15,white,true),LinearLayout.LayoutParams(0,-2,1f));r.addView(txt("${5-i} أهداف",13,green,true));c.addView(r);add(c,9)};add(txt("ملاحظة: قائمة الهدافين ثابتة تجريبياً ولا ترتبط بعدّ أهداف اللاعبين.",11,muted))}
    private fun adminPage(){heading("مركز إدارة البطولة","تحكّم بالبيانات المحفوظة على هذا الجهاز");val c=card();c.addView(txt("وضع الإدارة مفعّل",17,gold,true));c.addView(txt("أضف الفرق والمباريات وحدّث النتائج. لا يوجد اتصال بالإنترنت أو رفع خارجي.",12,muted));add(c);heading("إدارة المحتوى");add(button("+ إضافة فريق"){addTeam()});add(button("+ إضافة مباراة",gold){addMatch()});add(button("الانتقال إلى النتائج",Color.rgb(42,65,78)){tab="المباريات";render()});val b=card();b.addView(txt("حفظ البيانات",15,white,true));b.addView(txt("يتم حفظ التغييرات تلقائياً داخل التطبيق.",12,muted));add(b);add(button("إنهاء وضع الإدارة",Color.rgb(73,48,49)){admin=false;tab="الرئيسية";render()})}
    private fun login(){val input=EditText(this).apply{hint="رمز الإدارة";inputType=2};AlertDialog.Builder(this).setTitle("دخول الإدارة").setMessage("رمز النسخة التجريبية: 1234").setView(input).setPositiveButton("دخول"){_,_->if(input.text.toString()=="1234"){admin=true;tab="الإدارة";render()}else Toast.makeText(this,"الرمز غير صحيح",Toast.LENGTH_SHORT).show()}.setNegativeButton("إلغاء",null).show()}
    private fun addTeam(){val input=EditText(this).apply{hint="اسم الفريق"};AlertDialog.Builder(this).setTitle("إضافة فريق").setView(input).setPositiveButton("حفظ"){_,_->val n=input.text.toString().trim();if(n.isNotEmpty()&&teams.none{it.name==n}){teams.add(Team((teams.maxOfOrNull{it.id}?:0)+1,n));save();render()}else Toast.makeText(this,"اسم الفريق فارغ أو موجود مسبقاً",Toast.LENGTH_SHORT).show()}.setNegativeButton("إلغاء",null).show()}
    private fun addMatch(){val box=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(20),dp(8),dp(20),0)};val h=EditText(this).apply{hint="الفريق الأول"};val a=EditText(this).apply{hint="الفريق الثاني"};val d=EditText(this).apply{hint="موعد المباراة"};box.addView(h);box.addView(a);box.addView(d);AlertDialog.Builder(this).setTitle("إضافة مباراة").setView(box).setPositiveButton("إضافة"){_,_->val x=h.text.toString().trim();val y=a.text.toString().trim();if(x.isNotEmpty()&&y.isNotEmpty()&&x!=y){matches.add(Match((matches.maxOfOrNull{it.id}?:0)+1,x,y,date=d.text.toString().ifBlank{"قريباً"}));save();render()}else Toast.makeText(this,"أدخل فريقين مختلفين",Toast.LENGTH_SHORT).show()}.setNegativeButton("إلغاء",null).show()}
    private fun score(m:Match){val box=LinearLayout(this).apply{orientation=LinearLayout.HORIZONTAL;setPadding(dp(20),dp(8),dp(20),0)};val h=EditText(this).apply{hint=m.home;inputType=2;setText(if(m.hg>=0)m.hg.toString() else "")};val a=EditText(this).apply{hint=m.away;inputType=2;setText(if(m.ag>=0)m.ag.toString() else "")};box.addView(h,LinearLayout.LayoutParams(0,-2,1f));box.addView(a,LinearLayout.LayoutParams(0,-2,1f));AlertDialog.Builder(this).setTitle("تحديث النتيجة").setView(box).setPositiveButton("حفظ"){_,_->val x=h.text.toString().toIntOrNull();val y=a.text.toString().toIntOrNull();if(x!=null&&y!=null&&x>=0&&y>=0){val i=matches.indexOf(m);matches[i]=m.copy(hg=x,ag=y,date="انتهت");save();render()}else Toast.makeText(this,"أدخل نتيجة صحيحة",Toast.LENGTH_SHORT).show()}.setNegativeButton("إلغاء",null).show()}
}
