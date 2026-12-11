package com.nebula.launcher

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.app.role.RoleManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.*
import kotlin.math.roundToInt

/** The app-drawer entry point: launcher setup and settings. */
class SettingsActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("nebula_settings", MODE_PRIVATE) }
    private val white = Color.rgb(246, 246, 249)
    private val muted = Color.rgb(169, 169, 176)
    private var accent = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = 0
        showSettings()
    }

    private fun showSettings() {
        accent = when (prefs.getString("theme", "Nebula")) {
            "Violeta" -> Color.rgb(194, 165, 255)
            "Oceano" -> Color.rgb(117, 203, 255)
            else -> Color.WHITE
        }
        val isNight = prefs.getBoolean("night", true)
        val screenBackground = if (isNight) Color.BLACK else Color.rgb(20, 24, 34)
        val root = FrameLayout(this).apply { setBackgroundColor(screenBackground) }
        val watermark = ImageView(this).apply {
            setImageResource(com.nebula.launcher.R.drawable.logo_nebula_full)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = .09f
        }
        root.addView(watermark, FrameLayout.LayoutParams(dp(340), dp(340), Gravity.TOP or Gravity.END).apply { topMargin = -dp(30); rightMargin = -dp(75) })

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(26))
        }
        val back = TextView(this).apply {
            text = "‹"; textSize = 42f; setTextColor(white); gravity = Gravity.CENTER
            setOnClickListener { finish() }
        }
        content.addView(back, LinearLayout.LayoutParams(dp(48), dp(55)))

        val brand = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(4), 0, dp(16)) }
        val logo = ImageView(this).apply { setImageResource(com.nebula.launcher.R.drawable.logo_nebula); scaleType = ImageView.ScaleType.FIT_CENTER; setPadding(dp(5), dp(5), dp(5), dp(5)); background = glass(25) }
        brand.addView(logo, LinearLayout.LayoutParams(dp(78), dp(78)))
        val brandText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(14), 0, 0, 0) }
        brandText.addView(label("Nebula Launcher", 21f, white, true))
        brandText.addView(label("Movimento. Estilo. Performance.", 13f, muted, false).apply { setPadding(0, dp(3), 0, 0) })
        brand.addView(brandText)
        content.addView(brand)

        val active = isDefaultLauncher()
        val activation = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(dp(15), dp(10), dp(14), dp(10)); background = glass(24) }
        activation.addView(label("🚀", 24f, white, false).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(58), dp(52)))
        val activationText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, dp(5), 0) }
        activationText.addView(label("Ativar o Nebula Launcher", 15f, white, true))
        activationText.addView(label("Use o Nebula como seu launcher padrão.", 12f, muted, false).apply { setPadding(0, dp(3), 0, 0) })
        activation.addView(activationText, LinearLayout.LayoutParams(0, -2, 1f))
        val homeSwitch = Switch(this).apply { isChecked = active; buttonTintList = android.content.res.ColorStateList.valueOf(accent) }
        activation.addView(homeSwitch)
        homeSwitch.setOnClickListener { openDefaultHomeSettings() }
        activation.setOnClickListener { openDefaultHomeSettings() }
        content.addView(activation)

        section(content, "Personalização")
        row(content, "◉", "Tema e Aparência", "Altere o tema, cores e estilo do launcher.") { chooseTheme() }
        row(content, "▦", "Layout da Tela Inicial", "Configure o tamanho dos ícones, grade e espaçamento.") { chooseGrid() }
        row(content, "▧", "Plano de Fundo", "Defina um papel de parede ou use o dinâmico.") { chooseWallpaper() }
        row(content, "✦", "Animações e Efeitos", "Ative efeitos de transição e animações.") { toggle("animations", "Animações e Efeitos") }

        section(content, "Recursos Motion")
        row(content, "▱", "Gestos Avançados", "Use gestos para abrir apps, voltar e mais.") { showInfo("Gestos avançados", "Deslize para cima na tela inicial para abrir a biblioteca de apps. Toque em um ícone para abrir o aplicativo.") }
        switchRow(content, "≋", "Modo Motion", "Deixe o launcher mais fluido e animado.", "motion")
        row(content, "⠿", "Dock Inteligente", "Personalize o dock inferior.") { chooseDock() }
        row(content, "⊞", "Bloqueio de Apps", "Proteja seus aplicativos com senha.") { showInfo("Bloqueio de apps", "O Android não permite que um launcher bloqueie outros aplicativos sem uma permissão especial de acessibilidade. O Nebula não monitora nem intercepta seus apps; esse recurso não está ativado nesta versão.") }

        section(content, "Extras")
        row(content, "ϟ", "Limpeza Rápida", "Limpe cache e dados do launcher.") { cleanLauncherCache() }
        row(content, "▣", "Modo Janelas", "Abra apps em janelas flutuantes.") { showInfo("Modo Janelas", "Janelas flutuantes dependem do suporte do fabricante e da versão do Android. Se disponível, ative esse modo nas opções de desenvolvedor do seu dispositivo.") }
        switchRow(content, "☾", "Modo Noturno", "Ative o modo escuro automático.", "night")
        row(content, "ⓘ", "Sobre o Nebula Launcher", "Versão 1.0.0 • Desenvolvido com paixão.") {
            AlertDialog.Builder(this).setTitle("Nebula Launcher")
                .setMessage("Versão 1.0.0\n\nUm launcher independente para Android com tela inicial Liquid Glass, busca de apps e atalhos.\n\nO launcher personaliza a própria tela inicial; ele não modifica a interface interna de apps de terceiros.")
                .setPositiveButton("Fechar", null).show()
        }

        val scroll = ScrollView(this).apply { isFillViewport = true; clipToPadding = false; addView(content) }
        root.addView(scroll)
        setContentView(root)
    }

    @Deprecated("Role picker result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 104) showSettings()
    }

    private fun section(parent: LinearLayout, title: String) {
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(0, dp(22), 0, dp(9)) }
        row.addView(View(this).apply { background = solid(accent, 5) }, LinearLayout.LayoutParams(dp(6), dp(22)))
        row.addView(label(title, 15f, white, true).apply { setPadding(dp(10), 0, 0, 0) })
        parent.addView(row)
    }

    private fun row(parent: LinearLayout, icon: String, title: String, subtitle: String, action: () -> Unit) {
        val item = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(13), dp(7), dp(13), dp(7)); background = glass(26); isClickable = true; isFocusable = true }
        val glyph = label(icon, 25f, white, true).apply { gravity = Gravity.CENTER; includeFontPadding = false }
        item.addView(glyph, LinearLayout.LayoutParams(dp(58), dp(58)))
        val words = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, dp(5), 0) }
        words.addView(label(title, 14f, white, false))
        words.addView(label(subtitle, 11f, muted, false).apply { setPadding(0, dp(3), 0, 0) })
        item.addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        item.addView(label("›", 32f, muted, false).apply { gravity = Gravity.CENTER })
        item.setOnClickListener { action() }
        val lp = LinearLayout.LayoutParams(-1, dp(68)).apply { bottomMargin = dp(3) }
        parent.addView(item, lp)
    }

    private fun switchRow(parent: LinearLayout, icon: String, title: String, subtitle: String, key: String) {
        val item = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL; setPadding(dp(13), dp(7), dp(13), dp(7)); background = glass(26) }
        item.addView(label(icon, 25f, white, true).apply { gravity = Gravity.CENTER }, LinearLayout.LayoutParams(dp(58), dp(58)))
        val words = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8), 0, dp(5), 0) }
        words.addView(label(title, 14f, white, false))
        words.addView(label(subtitle, 11f, muted, false).apply { setPadding(0, dp(3), 0, 0) })
        item.addView(words, LinearLayout.LayoutParams(0, -2, 1f))
        val toggle = Switch(this).apply { isChecked = prefs.getBoolean(key, key == "motion" || key == "night"); buttonTintList = android.content.res.ColorStateList.valueOf(accent) }
        toggle.setOnCheckedChangeListener { _, checked ->
            prefs.edit().putBoolean(key, checked).apply()
            if (key == "night") showSettings()
        }
        item.addView(toggle)
        item.setOnClickListener { toggle.isChecked = !toggle.isChecked }
        parent.addView(item, LinearLayout.LayoutParams(-1, dp(68)).apply { bottomMargin = dp(3) })
    }

    private fun chooseTheme() {
        val options = arrayOf("Nebula", "Violeta", "Oceano")
        AlertDialog.Builder(this).setTitle("Tema e Aparência").setSingleChoiceItems(options, options.indexOf(prefs.getString("theme", "Nebula"))) { dialog, which ->
            prefs.edit().putString("theme", options[which]).apply(); dialog.dismiss(); showSettings()
        }.setNegativeButton("Cancelar", null).show()
    }

    private fun chooseGrid() {
        val options = arrayOf("3 colunas", "4 colunas", "5 colunas")
        val values = intArrayOf(3, 4, 5)
        val selected = (prefs.getInt("grid_columns", 4) - 3).coerceIn(0, 2)
        AlertDialog.Builder(this).setTitle("Grade da tela inicial").setSingleChoiceItems(options, selected) { dialog, which ->
            prefs.edit().putInt("grid_columns", values[which]).apply(); dialog.dismiss()
            Toast.makeText(this, "Grade atualizada", Toast.LENGTH_SHORT).show()
        }.setNegativeButton("Cancelar", null).show()
    }

    private fun chooseDock() {
        val options = arrayOf("4 aplicativos", "6 aplicativos", "8 aplicativos")
        val values = intArrayOf(4, 6, 8)
        val current = prefs.getInt("dock_count", 4)
        val selected = values.indexOf(current).coerceAtLeast(0)
        AlertDialog.Builder(this).setTitle("Dock Inteligente").setSingleChoiceItems(options, selected) { dialog, which ->
            prefs.edit().putInt("dock_count", values[which]).apply(); dialog.dismiss()
            Toast.makeText(this, "Dock atualizado", Toast.LENGTH_SHORT).show()
        }.setNegativeButton("Cancelar", null).show()
    }

    private fun chooseWallpaper() {
        try { startActivity(Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER)) }
        catch (_: Exception) {
            try { startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER)) }
            catch (_: Exception) { startActivity(Intent(Intent.ACTION_SET_WALLPAPER)) }
        }
    }

    private fun toggle(key: String, title: String) {
        val enabled = !prefs.getBoolean(key, true)
        prefs.edit().putBoolean(key, enabled).apply()
        Toast.makeText(this, "$title ${if (enabled) "ativadas" else "desativadas"}", Toast.LENGTH_SHORT).show()
    }

    private fun cleanLauncherCache() {
        val bytes = cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        cacheDir.listFiles()?.forEach { it.deleteRecursively() }
        AlertDialog.Builder(this).setTitle("Limpeza concluída")
            .setMessage("Cache do Nebula removido (${bytes / 1024} KB).\n\nO Android isola os dados de cada aplicativo. Para limpar o cache de outros apps, use Configurações do sistema.")
            .setPositiveButton("OK", null).show()
    }

    private fun openDefaultHomeSettings() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roles = getSystemService(RoleManager::class.java)
                if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), 104)
                    return
                }
            }
        } catch (_: Exception) { }
        try { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
        catch (_: Exception) { startActivity(Intent(Settings.ACTION_SETTINGS)) }
    }

    @Suppress("DEPRECATION")
    private fun isDefaultLauncher(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            try { return getSystemService(RoleManager::class.java)?.isRoleHeld(RoleManager.ROLE_HOME) == true } catch (_: Exception) { }
        }
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        return packageManager.resolveActivity(intent, 0)?.activityInfo?.packageName == packageName
    }

    private fun showInfo(title: String, message: String) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message).setPositiveButton("Entendi", null).show()
    }

    private fun glass(radius: Int) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radius).toFloat()
        setColor(Color.rgb(18, 18, 20))
        setStroke(dp(1), Color.argb(18, 255, 255, 255))
    }
    private fun solid(color: Int, radius: Int) = GradientDrawable().apply { shape = GradientDrawable.RECTANGLE; cornerRadius = dp(radius).toFloat(); setColor(color) }
    private fun label(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value; textSize = size; setTextColor(color); if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
        maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()
}
