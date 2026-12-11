package com.nebula.launcher

import android.app.Activity
import android.app.WallpaperManager
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.*
import android.text.Editable
import android.text.TextWatcher
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private val bg = Color.rgb(8, 13, 24)
    private val white = Color.rgb(245, 244, 255)
    private val muted = Color.rgb(154, 158, 181)
    private val purple: Int get() = when (getSharedPreferences("nebula_settings", MODE_PRIVATE).getString("theme", "Nebula")) {
        "Oceano" -> Color.rgb(117, 203, 255)
        else -> Color.rgb(194, 165, 255)
    }
    private val apps = mutableListOf<AppEntry>()
    private lateinit var root: FrameLayout
    private lateinit var drawer: LinearLayout
    private lateinit var search: EditText
    private var filter = ""

    data class AppEntry(val label: String, val packageName: String, val icon: android.graphics.drawable.Drawable)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        window.decorView.systemUiVisibility = 0
        loadApps()
        showHome()
    }

    private fun loadApps() {
        val pm = packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        val list = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        apps.clear()
        list.mapNotNull { ri ->
            val p = ri.activityInfo?.packageName ?: return@mapNotNull null
            if (p == packageName) return@mapNotNull null
            AppEntry(ri.loadLabel(pm).toString(), p, ri.loadIcon(pm))
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }.forEach { apps.add(it) }
    }

    private fun showHome() {
        root = FrameLayout(this).apply { setBackgroundColor(bg) }
        val wallpaper = try { WallpaperManager.getInstance(this).drawable } catch (_: Exception) { null }
        if (wallpaper != null) {
            val image = ImageView(this).apply {
                setImageDrawable(wallpaper)
                scaleType = ImageView.ScaleType.CENTER_CROP
                alpha = .42f
                if (Build.VERSION.SDK_INT >= 31) setRenderEffect(RenderEffect.createBlurEffect(28f, 28f, Shader.TileMode.CLAMP))
            }
            root.addView(image, FrameLayout.LayoutParams(-1, -1))
        }
        root.addView(View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.argb(205, 23, 19, 50), Color.argb(215, 9, 23, 42), Color.argb(235, 8, 13, 24)))
        }, FrameLayout.LayoutParams(-1, -1))
        val page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(24), dp(20), dp(24), dp(12)) }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val mark = TextView(this).apply {
            text = "✳"; textSize = 27f; setTextColor(white); gravity = Gravity.CENTER
            background = glass(100, .18f); layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
        }
        top.addView(mark)
        val title = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(12), 0, 0, 0) }
        title.addView(text("NEBULA", 14f, white, true))
        title.addView(text("LIQUID GLASS  ·  EDITION 01", 9f, muted, false))
        top.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(TextView(this).apply { text = "◷  ${java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())}"; textSize = 12f; setTextColor(white); gravity=Gravity.CENTER; background=glass(40,.12f); setPadding(dp(12),dp(9),dp(12),dp(9)) })
        page.addView(top)

        val hero = LinearLayout(this).apply {
            orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(20),dp(25),dp(20),dp(24)); background=glass(30,.09f)
        }
        val date = java.text.SimpleDateFormat("EEEE, d MMMM", java.util.Locale("pt","BR")).format(java.util.Date()).uppercase()
        hero.addView(text(date, 11f, purple, true))
        val clock = TextView(this).apply { text = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date()); textSize=58f; setTextColor(white); letterSpacing=-.04f; gravity=Gravity.CENTER }
        hero.addView(clock)
        hero.addView(text("Um espaço calmo para tudo o que importa.", 12f, muted, false))
        val heroLp=LinearLayout.LayoutParams(-1, -2); heroLp.topMargin=dp(28); page.addView(hero,heroLp)

        val appHeader=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; setPadding(dp(2), dp(24), dp(2), dp(10)) }
        appHeader.addView(text("SEUS APLICATIVOS", 11f, white, true),LinearLayout.LayoutParams(0,-2,1f))
        appHeader.addView(TextView(this).apply { text="VER TODOS  ↗"; textSize=10f; setTextColor(purple); setOnClickListener { showDrawer() } })
        page.addView(appHeader)
        val settings = getSharedPreferences("nebula_settings", MODE_PRIVATE)
        val favorites = apps.filter { isFavorite(it.label, it.packageName) }.take(8)
        val columns = settings.getInt("grid_columns", 4).coerceIn(3, 5)
        val favGrid = GridLayout(this).apply { columnCount=columns }
        favorites.forEach { favGrid.addView(appCell(it, true), GridLayout.LayoutParams().apply { width=0; height=dp(84); columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(dp(2),dp(3),dp(2),dp(3)) }) }
        if (favorites.isEmpty()) favGrid.addView(text("Instale apps para começar",12f,muted,false))
        page.addView(favGrid)

        val spacer=View(this); page.addView(spacer,LinearLayout.LayoutParams(1,0,1f))
        val dock=LinearLayout(this).apply { gravity=Gravity.CENTER; orientation=LinearLayout.HORIZONTAL; background=glass(28,.14f); setPadding(dp(8),dp(8),dp(8),dp(8)) }
        val dockCount = settings.getInt("dock_count", 4).coerceIn(4, 8)
        val dockApps=(favorites.take(dockCount).ifEmpty { apps.take(dockCount) })
        dockApps.forEach { a -> dock.addView(appCell(a,false),LinearLayout.LayoutParams(0,dp(60),1f).apply { setMargins(dp(4),0,dp(4),0) }) }
        dock.setOnClickListener { showDrawer() }
        page.addView(dock)
        page.addView(text("DESLIZE PARA CIMA  ·  TOQUE NO DOCK PARA ABRIR TUDO",9f,muted,false).apply { gravity=Gravity.CENTER; setPadding(0,dp(10),0,dp(3)) })
        val scroll=ScrollView(this).apply { isFillViewport=true; addView(page) }
        root.addView(scroll)
        var startY=0f
        root.setOnTouchListener { _, event ->
            when(event.action){ android.view.MotionEvent.ACTION_DOWN->{startY=event.y; true}; android.view.MotionEvent.ACTION_UP->{ if(startY-event.y>dp(55)) showDrawer(); true }; else->true }
        }
        setContentView(root)
    }

    private fun showDrawer() {
        val overlay=FrameLayout(this).apply { setBackgroundColor(Color.argb(170,4,7,14)) }
        val panel=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; setPadding(dp(22),dp(25),dp(22),dp(10)); background=GradientDrawable(GradientDrawable.Orientation.TL_BR,intArrayOf(Color.rgb(25,29,48),Color.rgb(13,19,34))).apply { cornerRadii=floatArrayOf(dp(30).toFloat(),dp(30).toFloat(),dp(30).toFloat(),dp(30).toFloat(),0f,0f,0f,0f) } }
        val handle=View(this).apply { background=solid(Color.argb(75,255,255,255),50); layoutParams=LinearLayout.LayoutParams(dp(42),dp(4)).apply { gravity=Gravity.CENTER; bottomMargin=dp(21) } }; panel.addView(handle)
        val heading=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL }
        heading.addView(text("Biblioteca",24f,white,true),LinearLayout.LayoutParams(0,-2,1f))
        heading.addView(text("${apps.size} APPS",10f,muted,true)); panel.addView(heading)
        panel.addView(text("Seu universo, em um só lugar.",12f,muted,false).apply { setPadding(0,dp(4),0,dp(18)) })
        search=EditText(this).apply {
            hint="⌕  Buscar aplicativos"; setHintTextColor(muted); setTextColor(white); textSize=14f; setSingleLine(true)
            imeOptions=EditorInfo.IME_ACTION_SEARCH; setPadding(dp(16),0,dp(14),0); background=glass(18,.11f)
        }
        panel.addView(search,LinearLayout.LayoutParams(-1,dp(52)))
        val categories=LinearLayout(this).apply { gravity=Gravity.CENTER_VERTICAL; orientation=LinearLayout.HORIZONTAL; setPadding(0,dp(14),0,dp(10)) }
        listOf("Todos","Social","Mídia","Utilitários").forEach { name ->
            val chip=TextView(this).apply { text=name; textSize=11f; setTextColor(if(name=="Todos")white else muted); gravity=Gravity.CENTER; background=if(name=="Todos")glass(22,.17f) else solid(Color.TRANSPARENT,22); setPadding(dp(13),dp(9),dp(13),dp(9)); setOnClickListener { filter=name; renderApps() } }
            categories.addView(chip,LinearLayout.LayoutParams(-2,-2).apply { marginEnd=dp(5) })
        }; panel.addView(categories)
        val scroller=ScrollView(this); drawer=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }; scroller.addView(drawer); panel.addView(scroller,LinearLayout.LayoutParams(-1,0,1f))
        search.addTextChangedListener(object:TextWatcher{override fun beforeTextChanged(s:CharSequence?,start:Int,count:Int,after:Int){};override fun onTextChanged(s:CharSequence?,start:Int,before:Int,count:Int){renderApps()};override fun afterTextChanged(s:Editable?) {}})
        val bottom=TextView(this).apply { text="NEBULA  ·  LIQUID GLASS"; textSize=9f; letterSpacing=.12f; setTextColor(muted); gravity=Gravity.CENTER; setPadding(0,dp(10),0,dp(4)) }; panel.addView(bottom)
        overlay.addView(panel,FrameLayout.LayoutParams(-1,dp(680),Gravity.BOTTOM))
        overlay.setOnClickListener { showHome() }; panel.setOnClickListener { }
        setContentView(overlay); renderApps()
    }

    private fun renderApps() {
        if(!::drawer.isInitialized) return
        drawer.removeAllViews()
        val q=if(::search.isInitialized) search.text.toString().trim().lowercase() else ""
        val shown=apps.filter { it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q) }.filter { app -> when(filter){"Social"-> listOf("whatsapp","instagram","facebook","telegram","tiktok","snapchat","x").any{app.packageName.contains(it,true)}; "Mídia"->listOf("youtube","spotify","netflix","primevideo","disney","twitch").any{app.packageName.contains(it,true)}; "Utilitários"->!listOf("whatsapp","instagram","facebook","telegram","tiktok","youtube","spotify","netflix").any{app.packageName.contains(it,true)}; else->true} }
        if(shown.isEmpty()){drawer.addView(text("Nenhum app encontrado.",13f,muted,false).apply { gravity=Gravity.CENTER; setPadding(0,dp(35),0,dp(35)) }); return}
        shown.chunked(4).forEach { rowApps ->
            val row=GridLayout(this).apply { columnCount=4; useDefaultMargins=false }
            rowApps.forEach { row.addView(appCell(it,true),GridLayout.LayoutParams().apply { width=0;height=dp(88);columnSpec=GridLayout.spec(GridLayout.UNDEFINED,1f); setMargins(dp(2),dp(2),dp(2),dp(3)) }) }
            drawer.addView(row)
        }
    }

    private fun appCell(app:AppEntry, label:Boolean): LinearLayout {
        val cell=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(dp(3),dp(4),dp(3),dp(4)); isClickable=true; isFocusable=true }
        val icon=ImageView(this).apply { setImageDrawable(app.icon); scaleType=ImageView.ScaleType.FIT_CENTER; setBackground(glass(20,.09f)); setPadding(dp(9),dp(9),dp(9),dp(9)) }
        cell.addView(icon,LinearLayout.LayoutParams(dp(50),dp(50)))
        if(label) cell.addView(TextView(this).apply { text=app.label; textSize=10f; setTextColor(white); gravity=Gravity.CENTER; maxLines=1; ellipsize=android.text.TextUtils.TruncateAt.END; setPadding(0,dp(6),0,0) })
        cell.setOnClickListener { launchApp(app) }
        cell.setOnTouchListener { view, event ->
            val motionOn = getSharedPreferences("nebula_settings", MODE_PRIVATE).getBoolean("motion", true)
            val animationsOn = getSharedPreferences("nebula_settings", MODE_PRIVATE).getBoolean("animations", true)
            if (motionOn && animationsOn) {
                when (event.action) {
                    android.view.MotionEvent.ACTION_DOWN -> view.animate().scaleX(.94f).scaleY(.94f).setDuration(110).start()
                    android.view.MotionEvent.ACTION_UP, android.view.MotionEvent.ACTION_CANCEL -> view.animate().scaleX(1f).scaleY(1f).setDuration(170).start()
                }
            }
            false
        }
        cell.setOnLongClickListener { android.widget.Toast.makeText(this,app.label,android.widget.Toast.LENGTH_SHORT).show(); true }
        return cell
    }

    private fun launchApp(app:AppEntry) { try { packageManager.getLaunchIntentForPackage(app.packageName)?.let { it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(it) } } catch (_:Exception) {} }
    private fun isFavorite(label:String,pkg:String):Boolean = listOf("phone","dialer","camera","message","whatsapp","instagram","youtube","spotify","telegram","tiktok","chrome","browser").any{label.contains(it,true)||pkg.contains(it,true)}
    private fun glass(radius:Int,alpha:Float):GradientDrawable = GradientDrawable().apply { shape=GradientDrawable.RECTANGLE; cornerRadius=dp(radius).toFloat(); setColor(Color.argb((255*alpha).roundToInt(),240,240,255)); setStroke(dp(1),Color.argb(36,255,255,255)) }
    private fun solid(color:Int,radius:Int)=GradientDrawable().apply{shape=GradientDrawable.RECTANGLE;cornerRadius=dp(radius).toFloat();setColor(color)}
    private fun text(value:String,size:Float,color:Int,bold:Boolean)=TextView(this).apply{text=value;textSize=size;setTextColor(color);if(bold)setTypeface(typeface,android.graphics.Typeface.BOLD)}
    private fun dp(v:Int)= (v*resources.displayMetrics.density).roundToInt()
    @Deprecated("Back behavior") override fun onBackPressed(){if(::root.isInitialized)showHome()else super.onBackPressed()}
}
