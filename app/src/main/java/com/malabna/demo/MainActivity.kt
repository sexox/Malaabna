package com.malabna.demo

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject

data class Team(val id:Int, val name:String, val played:Int=0, val won:Int=0, val drawn:Int=0, val lost:Int=0, val gf:Int=0, val ga:Int=0) {
    val pts:Int get() = won*3+drawn
}
data class Match(val id:Int, val home:String, val away:String, val hg:Int=-1, val ag:Int=-1, val date:String="قريباً")

class MainActivity : Activity() {
    private val bg = Color.rgb(10,18,28)
    private val panel = Color.rgb(22,34,47)
    private val green = Color.rgb(30,190,120)
    private val gold = Color.rgb(245,190,75)
    private val white = Color.WHITE
    private val muted = Color.rgb(166,181,194)
    private lateinit var root: LinearLayout
    private lateinit var content: LinearLayout
    private lateinit var prefs: android.content.SharedPreferences
    private val teams = mutableListOf<Team>()
    private val matches = mutableListOf<Match>()
    private var tab = "الرئيسية"
    private var admin = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = getSharedPreferences("malabna_local", MODE_PRIVATE)
        loadData()
        if (teams.isEmpty()) seed()
        buildShell()
        showTab()
    }

    private fun seed() {
        val names = listOf("النجوم","الصقور","الأسود","الفرسان","الأبطال","النسور","الشباب","الشرطة","الزوراء","الطلبة","الكرخ","الميناء","النفط","الكهرباء","الحدود","القوة الجوية","الشرطة الرياضي","السلام","الرافدين","الكرامة","الاتحاد","الوحدة","الأمل","النصر","الوفاء","الحرية","النهضة","الفيحاء","الفتح","اليرموك","الأنوار","البرق","العاصفة","النسيم","الغدير","الفجر","الفرات","دجلة","ميسان","العمارة","البصرة","بغداد","كربلاء","النجف","ديالى","الأنبار","نينوى","السماوة","الحلة","الكوت","الديوانية","الناصرية","تكريت","أربيل","دهوك")
        names.forEachIndexed { i,n -> teams.add(Team(i+1,n)) }
        matches.addAll(listOf(
            Match(1,"النجوم","الصقور",2,1,"انتهت"),
            Match(2,"الأسود","الفرسان",1,1,"انتهت"),
            Match(3,"الأبطال","النسور",-1,-1,"اليوم 6:00 م"),
            Match(4,"الشباب","الشرطة",-1,-1,"غداً 5:00 م"),
            Match(5,"الزوراء","الطلبة",-1,-1,"الجمعة 7:00 م")
        ))
        saveData()
    }

    private fun loadData() {
        try {
            val tj = JSONArray(prefs.getString("teams","[]"))
            for(i in 0 until tj.length()) { val o=tj.getJSONObject(i); teams.add(Team(o.getInt("id"),o.getString("name"),o.optInt("played"),o.optInt("won"),o.optInt("drawn"),o.optInt("lost"),o.optInt("gf"),o.optInt("ga"))) }
            val mj = JSONArray(prefs.getString("matches","[]"))
            for(i in 0 until mj.length()) { val o=mj.getJSONObject(i); matches.add(Match(o.getInt("id"),o.getString("home"),o.getString("away"),o.optInt("hg",-1),o.optInt("ag",-1),o.optString("date","قريباً"))) }
        } catch (_:Exception) { teams.clear(); matches.clear() }
    }

    private fun saveData() {
        val tj=JSONArray(); teams.forEach { t -> tj.put(JSONObject().put("id",t.id).put("name",t.name).put("played",t.played).put("won",t.won).put("drawn",t.drawn).put("lost",t.lost).put("gf",t.gf).put("ga",t.ga)) }
        val mj=JSONArray(); matches.forEach { m -> mj.put(JSONObject().put("id",m.id).put("home",m.home).put("away",m.away).put("hg",m.hg).put("ag",m.ag).put("date",m.date)) }
        prefs.edit().putString("teams",tj.toString()).putString("matches",mj.toString()).apply()
    }

    private fun buildShell() {
        root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setBackgroundColor(bg); layoutDirection=View.LAYOUT_DIRECTION_RTL }
        val header=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,22,20,16); setBackgroundColor(Color.rgb(15,27,40)) }
        header.addView(label("MALABNA  |  ملعبنا",24,gold,true))
        header.addView(label("بطولات ملعبنا بين يديك",13,muted,false))
        root.addView(header)
        val nav=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; setPadding(6,8,6,8); setBackgroundColor(panel) }
        listOf("الرئيسية","المباريات","الترتيب","الفرق","الهدافون","الإدارة").forEach { name ->
            val b=Button(this).apply { text=name; textSize=10f; isAllCaps=false; setTextColor(if(tab==name) gold else white); setBackgroundColor(Color.TRANSPARENT); setOnClickListener { if(name=="الإدارة" && !admin) adminLogin() else { tab=name; showTab() } } }
            nav.addView(b,LinearLayout.LayoutParams(0,48,1f))
        }
        root.addView(nav)
        val scroll=ScrollView(this)
        content=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,16,16,28) }
        scroll.addView(content)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        setContentView(root)
    }

    private fun label(s:String,size:Int,color:Int,bold:Boolean=false)=TextView(this).apply { text=s; textSize=size.toFloat(); setTextColor(color); if(bold) typeface=Typeface.DEFAULT_BOLD; gravity=Gravity.RIGHT; setPadding(0,5,0,5) }
    private fun card():LinearLayout=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(16,13,16,13); setBackgroundColor(panel); layoutDirection=View.LAYOUT_DIRECTION_RTL }
    private fun addCard(v:View) { val p=LinearLayout.LayoutParams(-1,-2); p.bottomMargin=12; content.addView(v,p) }
    private fun action(text:String, color:Int=green, click:()->Unit):Button=Button(this).apply { this.text=text; textSize=13f; isAllCaps=false; setTextColor(Color.BLACK); setBackgroundColor(color); setOnClickListener { click() } }
    private fun heading(s:String) { content.addView(label(s,20,white,true).apply { setPadding(0,8,0,12) }) }

    private fun showTab() {
        content.removeAllViews()
        when(tab) {
            "الرئيسية" -> {
                heading("أهلاً بك في ملعبنا")
                val c=card()
                c.addView(label("كل تفاصيل البطولة في مكان واحد",17,gold,true))
                c.addView(label("نسخة تجريبية تعمل دون إنترنت — جميع البيانات محفوظة على جهازك.",13,muted))
                addCard(c)
                val stats=card()
                stats.addView(label("إحصائيات البطولة",17,white,true))
                stats.addView(label("الفرق: ${teams.size}     •     المباريات: ${matches.size}",16,green,true))
                stats.addView(label("المباريات المكتملة: ${matches.count{it.hg>=0}}",13,muted))
                addCard(stats)
                heading("آخر المباريات")
                matches.take(4).forEach { matchCard(it,false) }
                addCard(action("عرض جميع المباريات") { tab="المباريات"; showTab() })
            }
            "المباريات" -> {
                heading("المباريات والنتائج")
                matches.forEach { matchCard(it,admin) }
                if(admin) addCard(action("+ إضافة مباراة",gold) { addMatchDialog() })
            }
            "الترتيب" -> {
                heading("جدول الترتيب")
                val rows=teams.map { t -> calculate(t) }.sortedWith(compareByDescending<Team>{it.pts}.thenByDescending{it.gf-it.ga}.thenByDescending{it.gf})
                val c=card()
                c.addView(label("المركز       الفريق                         لعب   ف   ت   خ   نقاط",11,gold,true))
                rows.take(60).forEachIndexed { i,t -> c.addView(label("${i+1}.   ${t.name}                         ${t.played}     ${t.won}   ${t.drawn}   ${t.lost}     ${t.pts}",12,white)) }
                addCard(c)
            }
            "الفرق" -> {
                heading("الفرق المشاركة  •  ${teams.size}")
                teams.forEach { t ->
                    val c=card(); c.addView(label("⚽  ${t.name}",16,white,true))
                    c.addView(label("لعب ${calculate(t).played}  |  النقاط ${calculate(t).pts}",12,muted))
                    if(admin) c.addView(action("حذف الفريق",Color.LTGRAY) { teams.remove(t); saveData(); showTab() })
                    addCard(c)
                }
                if(admin) addCard(action("+ إضافة فريق") { addTeamDialog() })
            }
            "الهدافون" -> {
                heading("قائمة الهدافين")
                val c=card()
                listOf("أحمد علي","محمد كريم","حيدر حسن","مصطفى سعد","علي جاسم").forEachIndexed { i,n -> c.addView(label("${i+1}.  $n                 ${5-i} أهداف",15,white)) }
                c.addView(label("قائمة توضيحية للنسخة التجريبية.",12,muted))
                addCard(c)
            }
            "الإدارة" -> {
                heading("لوحة الإدارة")
                val c=card()
                c.addView(label("وضع الإدارة التجريبي مفعّل",17,gold,true))
                c.addView(label("تستطيع إضافة الفرق والمباريات وتعديل النتائج. لا يوجد حساب أو اتصال خارجي في هذه النسخة.",13,muted))
                addCard(c)
                addCard(action("إضافة فريق") { addTeamDialog() })
                addCard(action("إضافة مباراة",gold) { addMatchDialog() })
                addCard(action("تصدير نسخة احتياطية") { Toast.makeText(this,"البيانات محفوظة محلياً على الجهاز.",Toast.LENGTH_LONG).show() })
                addCard(action("إنهاء وضع الإدارة",Color.LTGRAY) { admin=false; tab="الرئيسية"; showTab() })
            }
        }
    }

    private fun calculate(t:Team):Team {
        var p=0; var w=0; var d=0; var l=0; var gf=0; var ga=0
        matches.filter { it.hg>=0 && (it.home==t.name || it.away==t.name) }.forEach { m ->
            val home=m.home==t.name; val a=if(home) m.hg else m.ag; val b=if(home) m.ag else m.hg
            p++; gf+=a; ga+=b; if(a>b) w++ else if(a==b) d++ else l++
        }
        return t.copy(played=p,won=w,drawn=d,lost=l,gf=gf,ga=ga)
    }

    private fun matchCard(m:Match, editable:Boolean) {
        val c=card()
        c.addView(label("${m.home}     ${if(m.hg>=0) m.hg.toString() else "—"}  :  ${if(m.ag>=0) m.ag.toString() else "—"}     ${m.away}",16,white,true))
        c.addView(label(m.date,12,muted))
        if(editable) c.addView(action(if(m.hg>=0) "تعديل النتيجة" else "إدخال النتيجة") { scoreDialog(m) })
        addCard(c)
    }

    private fun adminLogin() {
        val input=EditText(this).apply { hint="رمز الإدارة التجريبي"; inputType=2 }
        AlertDialog.Builder(this).setTitle("دخول الإدارة").setMessage("رمز النسخة التجريبية: 1234").setView(input)
            .setPositiveButton("دخول") { _,_ -> if(input.text.toString()=="1234") { admin=true; tab="الإدارة"; showTab() } else Toast.makeText(this,"الرمز غير صحيح",Toast.LENGTH_SHORT).show() }
            .setNegativeButton("إلغاء",null).show()
    }

    private fun addTeamDialog() {
        val input=EditText(this).apply { hint="اسم الفريق" }
        AlertDialog.Builder(this).setTitle("إضافة فريق").setView(input).setPositiveButton("حفظ") { _,_ ->
            val n=input.text.toString().trim()
            if(n.isNotEmpty() && teams.none{it.name==n}) { teams.add(Team((teams.maxOfOrNull{it.id}?:0)+1,n)); saveData(); showTab() }
        }.setNegativeButton("إلغاء",null).show()
    }

    private fun addMatchDialog() {
        val box=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(20,8,20,0) }
        val h=EditText(this).apply { hint="اسم الفريق الأول" }
        val a=EditText(this).apply { hint="اسم الفريق الثاني" }
        val d=EditText(this).apply { hint="موعد المباراة" }
        box.addView(h); box.addView(a); box.addView(d)
        AlertDialog.Builder(this).setTitle("إضافة مباراة").setView(box).setPositiveButton("إضافة") { _,_ ->
            if(h.text.isNotBlank() && a.text.isNotBlank() && h.text.toString()!=a.text.toString()) {
                matches.add(Match((matches.maxOfOrNull{it.id}?:0)+1,h.text.toString(),a.text.toString(),date=d.text.toString().ifBlank{"قريباً"})); saveData(); showTab()
            }
        }.setNegativeButton("إلغاء",null).show()
    }

    private fun scoreDialog(m:Match) {
        val box=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; setPadding(20,8,20,0) }
        val h=EditText(this).apply { hint="أهداف ${m.home}"; inputType=2; setText(if(m.hg>=0)m.hg.toString() else "") }
        val a=EditText(this).apply { hint="أهداف ${m.away}"; inputType=2; setText(if(m.ag>=0)m.ag.toString() else "") }
        box.addView(h,LinearLayout.LayoutParams(0,-2,1f)); box.addView(a,LinearLayout.LayoutParams(0,-2,1f))
        AlertDialog.Builder(this).setTitle("تحديث النتيجة").setView(box).setPositiveButton("حفظ") { _,_ ->
            val hg=h.text.toString().toIntOrNull(); val ag=a.text.toString().toIntOrNull()
            if(hg!=null && ag!=null) { val i=matches.indexOf(m); matches[i]=m.copy(hg=hg,ag=ag,date="انتهت"); saveData(); showTab() }
        }.setNegativeButton("إلغاء",null).show()
    }
}
