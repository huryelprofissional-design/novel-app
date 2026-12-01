package com.huryel.novely.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huryel.novely.data.Fx
import com.huryel.novely.ui.theme.LocalPaleta
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ───────── Janelas de sistema (design do autor: "Janelas de Sistema.html", 2026-12-01) ─────────
// Uma cor de destaque gera todas as outras. Fixas: o alerta e a barra de HP (vermelho) e as raridades.

/** Cor das janelas imposta por quem chama (null = a do ajuste do leitor). */
val LocalCorSistema = staticCompositionLocalOf<Color?> { null }

private val SisPadrao = Color(0xFF4FB6FF)
private val SisPerigo = Color(0xFFFF3D55)
private val SisHp = Color(0xFFFF4D5E)
private val SisBom = Color(0xFF5FF5A0)
private val SisMal = Color(0xFFFF4D5E)

/** Cores prontas (mesmos nomes do seletor do HTML). */
val PALETA_SISTEMA: List<Pair<String, Color>> = listOf(
    "Azul" to Color(0xFF4FB6FF), "Ciano" to Color(0xFF38E8E0), "Violeta" to Color(0xFFA47BFF), "Carmesim" to Color(0xFFFF4D6A), "Dourado" to Color(0xFFF2C14E),
    "Esmeralda" to Color(0xFF3DDC97), "Rosa" to Color(0xFFFF7AC6), "Laranja" to Color(0xFFFF9A3C), "Prata" to Color(0xFFC9D4E5),
)

/** "violeta", "Dourado", "#a47bff"… → cor. */
fun corDeNome(s0: String): Color? {
    val s = Fx.chave(s0)
    if (s.startsWith("#") && s.length == 7) s.drop(1).toLongOrNull(16)?.let { return Color(0xFF000000L or it) }
    return when (s) {
        "azul" -> PALETA_SISTEMA[0].second; "ciano" -> PALETA_SISTEMA[1].second; "violeta", "roxo", "roxa", "lilas", "ametista" -> PALETA_SISTEMA[2].second
        "carmesim", "vermelho", "vermelha" -> PALETA_SISTEMA[3].second; "dourado", "dourada", "ouro", "amarelo" -> PALETA_SISTEMA[4].second
        "esmeralda", "verde" -> PALETA_SISTEMA[5].second; "rosa" -> PALETA_SISTEMA[6].second; "laranja" -> PALETA_SISTEMA[7].second
        "prata", "cinza", "branco" -> PALETA_SISTEMA[8].second
        else -> null
    }
}

internal class CoresSis(val ac: Color) {
    val hi = lerp(ac, Color.White, 0.5f)
    val ink = lerp(Color(0xFFEEF2F8), ac, 0.08f)
    val mut = lerp(Color(0xFF7E8698), ac, 0.35f)
    val ln = ac.copy(alpha = 0.45f)
    val ln2 = ac.copy(alpha = 0.18f)
    val bg = lerp(Color(0xFF04060B), ac, 0.09f)
}

private val FonteUi: FontFamily by lazy {
    runCatching { FontFamily(androidx.compose.ui.text.font.Typeface(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.NORMAL))) }
        .getOrDefault(FontFamily.SansSerif)
}
private val FonteNome get() = com.huryel.novely.ui.theme.Newsreader

@Composable
internal fun corSistemaAtual(): Color {
    LocalCorSistema.current?.let { return it }
    if (LocalFxFinal.current) return SisPadrao
    val pref = remember { runCatching { com.huryel.novely.NovelyApp.instancia.prefs.corSistema }.getOrNull() } ?: return SisPadrao
    val v by pref.estado.collectAsState()
    return corDeNome(v) ?: SisPadrao
}

@Composable
internal fun brilhoSistemaLigado(): Boolean {
    if (LocalFxFinal.current) return false
    val pref = remember { runCatching { com.huryel.novely.NovelyApp.instancia.prefs.brilhoSistema }.getOrNull() }
    val v = pref?.estado?.collectAsState()?.value ?: true
    return v && !reduzirAnimacoes()
}

// ───────── ícones (mesmos traços do HTML) ─────────

private fun circ(cx: Float, cy: Float, r: Float) = "M${cx - r} ${cy}a$r $r 0 1 0 ${2 * r} 0a$r $r 0 1 0 ${-2 * r} 0"

internal object IconeSis {
    private fun v(nome: String, larg: Float, vararg d: String): ImageVector = ImageVector.Builder(nome, 24.dp, 24.dp, 24f, 24f).apply {
        d.forEach { p ->
            if (p.startsWith("F:")) addPath(addPathNodes(p.drop(2)), fill = SolidColor(Color.White))
            else addPath(addPathNodes(p), stroke = SolidColor(Color.White), strokeLineWidth = larg, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
        }
    }.build()
    val forca by lazy { v("for", 2f, "M14.5 3.5h6v6L9 21l-6-6z", "M5 13l6 6M3 21l2.5-2.5") }
    val agi by lazy { v("agi", 2f, "M13 2 4 14h7l-1 8 9-12h-7z") }
    val vig by lazy { v("vig", 2f, "M12 21s-8-5.5-8-11a4.5 4.5 0 0 1 8-2.8A4.5 4.5 0 0 1 20 10c0 5.5-8 11-8 11z") }
    val men by lazy { v("men", 2f, "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z", circ(12f, 12f, 3f)) }
    val des by lazy { v("des", 2f, circ(12f, 12f, 6f), "M12 2v5M12 17v5M2 12h5M17 12h5") }
    val sor by lazy { v("sor", 2f, "M12 3l2.7 5.6 6.1.9-4.4 4.3 1 6.1L12 17l-5.4 2.9 1-6.1L3.2 9.5l6.1-.9z") }
    val mp by lazy { v("mp", 2f, "M12 3s6 7 6 11a6 6 0 0 1-12 0c0-4 6-11 6-11z") }
    val xp by lazy { v("xp", 2f, "M12 2l3 7 7 3-7 3-3 7-3-7-7-3 7-3z") }
    val passo by lazy { v("step", 2f, "M4 5l7 7-7 7M12 5l7 7-7 7") }
    val relogio by lazy { v("clock", 2f, circ(12f, 12f, 9f), "M12 7v5l3 2") }
    val alcance by lazy { v("range", 2f, "M3 12h18M7 8l-4 4 4 4M17 8l4 4-4 4") }
    val aviso by lazy { v("warn", 2f, "M12 3l10 18H2z", "M12 10v5M12 18v.01") }
    val check by lazy { v("check", 3f, "M5 12l5 5 9-10") }
    val sino by lazy { v("bell", 2f, "M6 9a6 6 0 0 1 12 0c0 6 3 7 3 7H3s3-1 3-7", "M10 20a2 2 0 0 0 4 0") }
    val coroa by lazy { v("crown", 2f, "M3 18h18L19 7l-4 5-3-7-3 7-4-5z") }
    val presente by lazy { v("gift", 2f, "M3 9h18v4H3zM5 13v8h14v-8M12 9v12M12 9S10 4 7.5 5 9 9 12 9s4.5-3 4.5-4-2.5-1-4.5 4") }
    val pocao by lazy { v("potion", 2f, "M9 3h6M10 3v5L5 18a2 2 0 0 0 2 3h10a2 2 0 0 0 2-3l-5-10V3", "M7 15h10") }
    val gema by lazy { v("gem", 2f, "M6 3h12l4 6-10 12L2 9z", "M2 9h20M12 21 9 9l3-6 3 6z") }
    val moeda by lazy { v("coin", 2f, circ(12f, 12f, 9f), circ(12f, 12f, 5f)) }
    val pergaminho by lazy { v("scroll", 2f, "M7 4h11a2 2 0 0 1 0 4H7M7 4a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h10V8M9 12h6M9 16h4") }
    val escudo by lazy { v("shield", 2f, "M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z") }
    val chave by lazy { v("key", 2f, circ(8f, 15f, 4f), "M11 12l9-9M16 7l3 3M18 5l2 2") }
    val caveira by lazy { v("skull", 2f, "M12 3a8 8 0 0 0-5 14v3h10v-3a8 8 0 0 0-5-14z", "F:" + circ(9f, 11f, 1.5f), "F:" + circ(15f, 11f, 1.5f), "M10 20v-2M14 20v-2") }
    val trofeu by lazy { v("trophy", 2f, "M8 21h8M12 16v5M7 4h10v5a5 5 0 0 1-10 0zM7 6H4a3 3 0 0 0 3 4M17 6h3a3 3 0 0 1-3 4") }
    val bolsa by lazy { v("bag", 2f, "M5 8h14l-1 13H6zM9 8V6a3 3 0 0 1 6 0v2") }
    val sobe by lazy { v("up", 2f, "M6 15l6-6 6 6M6 21l6-6 6 6M6 9l6-6 6 6") }

    /** Ícone de um atributo (FOR, AGI…). */
    fun deAtributo(s: String): ImageVector = when (Fx.chave(s).take(3)) {
        "for", "str" -> forca; "agi", "vel", "spd" -> agi; "vig", "vit", "con", "hp" -> vig; "men", "int", "sab", "wis", "per" -> men
        "des", "dex", "pre" -> des; "sor", "luc", "car" -> sor; "mp", "man" -> mp; else -> xp
    }

    /** Ícone de um item pelo nome (espada, poção, moeda…). */
    fun deItem(nome: String): ImageVector {
        val n = Fx.chave(nome)
        fun tem(vararg p: String) = p.any { it in n }
        return when {
            tem("espada", "adaga", "lamina", "arma", "machado", "lanca", "faca", "golpe") -> forca
            tem("pocao", "elixir", "frasco") -> pocao
            tem("nucleo", "gema", "cristal", "fragmento", "pedra", "joia") -> gema
            tem("moeda", "ouro", "prata", "cobre", "dinheiro", "saldo") -> moeda
            tem("chave", "portal") -> chave
            tem("escudo", "armadura", "defesa", "protecao") -> escudo
            tem("grimorio", "pergaminho", "livro", "mapa", "carta") -> pergaminho
            tem("titulo", "coroa", "rei") -> coroa
            tem("experiencia", "xp", "exp") -> xp
            tem("caixa", "bau", "presente") -> presente
            tem("sombra", "passo", "furtiv") -> passo
            tem("vida", "vigor", "vitalidade", "coracao") -> vig
            else -> bolsa
        }
    }
}

private val NOMES_ATRIB = mapOf("FOR" to "Força", "AGI" to "Agilidade", "VIG" to "Vigor", "MEN" to "Mente", "DES" to "Destreza", "SOR" to "Sorte", "INT" to "Inteligência",
    "VIT" to "Vitalidade", "RES" to "Resistência", "PER" to "Percepção", "CAR" to "Carisma", "SAB" to "Sabedoria", "CON" to "Constituição", "VEL" to "Velocidade")

// ───────── formas ─────────

private val Moldura = CutCornerShape(16.dp)
private val BotaoForma = CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp)
private val ParaleloBarra = GenericShape { s, _ -> val d = s.height * 0.33f; moveTo(d, 0f); lineTo(s.width, 0f); lineTo(s.width - d, s.height); lineTo(0f, s.height); close() }
private val ParaleloChip = GenericShape { s, _ -> val d = s.height * 0.2f; moveTo(d, 0f); lineTo(s.width, 0f); lineTo(s.width - d, s.height); lineTo(0f, s.height); close() }
private val Hexagono = GenericShape { s, _ ->
    moveTo(s.width / 2, 0f); lineTo(s.width, s.height * 0.25f); lineTo(s.width, s.height * 0.75f); lineTo(s.width / 2, s.height); lineTo(0f, s.height * 0.75f); lineTo(0f, s.height * 0.25f); close()
}

// ───────── regras de leitura dos campos ─────────

private val RX_NIVEL = Regex("^(n[ií]vel|nv\\.?|lv\\.?|level)\\s*:?\\s*(\\d+)$", RegexOption.IGNORE_CASE)
private val RX_ATRIB = Regex("^([A-ZÇÃÉÍÓÚ]{2,5})\\s*:?\\s+(\\d[\\d.,]*)\\s*(\\+\\d+)?$")
private val RX_GANHO = Regex("^(.+?)\\s*:?\\s+([+−-]\\d[\\d.,%]*)$")
private val RX_QTD = Regex("\\s*[x×]\\s*(\\d[\\d.,]*)$")
private val RX_TEMPO = Regex("^(\\d{1,2}:)?\\d{1,2}:\\d{2}$")
private val RX_COR = Regex("^cor\\s*:\\s*(.+)$", RegexOption.IGNORE_CASE)
private val RX_PROGRESSO = Regex("\\s+(\\d+[,.]?\\d*\\s*/\\s*\\d+|—)$")
private val RX_SELECIONADO = Regex("^(\\*|✓|✔|\\[x\\])\\s*", RegexOption.IGNORE_CASE)

/** "Rank: E · Recompensa: 3 moedas · Contato: Orla" num campo só vira um campo por parte. */
private fun espalhar(cs: List<String>): List<String> = cs.flatMap { s ->
    val ps = s.split(" · ")
    if (ps.size >= 2 && ps.count { ':' in it } >= 2) ps.map { it.trim() }.filter { it.isNotEmpty() } else listOf(s)
}
private fun ehCurto(s: String, max: Int = 14) = s.length <= max && ':' !in s && lerLinhaRpg(s) is LinhaRpg.Txt
private fun botoesNoFim(cs: List<String>, min: Int = 1): Pair<List<String>, List<String>> {
    var n = 0
    while (n < cs.size - min && n < 2 && ehCurto(cs[cs.size - 1 - n])) n++
    return cs.dropLast(n) to cs.takeLast(n)
}
private fun fmtSis(v: Float): String = kotlin.math.round(v).toLong().let { if (it >= 1000) String.format(java.util.Locale("pt", "BR"), "%,d", it) else it.toString() }
private fun destaque(s: String, cor: Color) = buildAnnotatedString {
    var i = 0
    while (i < s.length) {
        val a = s.indexOf("**", i)
        if (a < 0) { append(s.substring(i)); break }
        val b = s.indexOf("**", a + 2)
        if (b < 0) { append(s.substring(i)); break }
        append(s.substring(i, a)); withStyle(SpanStyle(color = cor, fontWeight = FontWeight.Bold)) { append(s.substring(a + 2, b)) }
        i = b + 2
    }
}

// ───────── entrada ─────────

/** Uma janela de sistema. [modo] = tipo de janela, [titulo] = texto do cabeçalho. */
@Composable
internal fun FxSistema(modo: String, titulo: String, campos0: List<String>, vez: Int) {
    val corCampo = campos0.firstNotNullOfOrNull { RX_COR.find(it.trim())?.let { m -> corDeNome(m.groupValues[1]) } }
    val campos = campos0.filter { RX_COR.find(it.trim()) == null }
    val base = corSistemaAtual()
    val perigo = modo == "alerta"
    val c = remember(base, corCampo, perigo) { CoresSis(if (perigo) SisPerigo else corCampo ?: base) }
    when (modo) {
        "status" -> JanStatus(titulo, campos, c, vez)
        "skill" -> JanSkill(titulo, campos, c, vez)
        "levelup" -> JanLevelUp(titulo, campos, c, vez)
        "toast" -> JanToast(campos, c, vez)
        "missao" -> JanMissao(titulo, campos, c, vez)
        "item" -> JanItem(titulo, campos, c, vez)
        "titulo" -> JanTitulo(titulo, campos, c, vez)
        "alerta" -> JanAlerta(titulo, campos, c, vez)
        "caixa" -> JanCaixa(titulo, campos, c, vez)
        "caixas" -> JanCaixas(titulo, campos, c, vez)
        "recompensas" -> JanRecompensas(titulo, campos, c, vez)
        "escolha" -> JanEscolha(titulo, campos, c, vez)
        "inventario" -> JanInventario(titulo, campos, c, vez)
        "loja" -> JanLoja(titulo, campos, c, vez)
        "habilidades" -> JanHabilidades(titulo, campos, c, vez)
        "evolucao" -> JanEvolucao(titulo, campos, c, vez)
        "condicao" -> JanCondicao(titulo, campos, c, vez)
        "conquista" -> JanConquista(titulo, campos, c, vez)
        "mensagem" -> JanMensagem(titulo, campos, c, vez)
        "portal" -> JanPortal(titulo, campos, c, vez)
        "decisao" -> JanDecisao(titulo, campos, c, vez)
        else -> JanGenerica(titulo, campos, c, vez, comNome = modo == "janela+nome")
    }
}

// ───────── moldura ─────────

@Composable
internal fun MolduraSis(c: CoresSis, titulo: String?, vez: Int, perigo: Boolean = false, conteudo: @Composable ColumnScope.() -> Unit) {
    val t = progresso(vez, 450)
    val abre = suave(t)
    val brilho = brilhoSistemaLigado()
    // animações sem fim só com o brilho ligado (desligado, nada fica pedindo quadro)
    val parado = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    val inf = if (brilho) rememberInfiniteTransition(label = "sis") else null
    val volta = inf?.animateFloat(0f, 1f, infiniteRepeatable(tween(if (perigo) 2200 else 5000, easing = LinearEasing)), label = "volta") ?: parado
    val varre = inf?.animateFloat(-0.45f, 1.6f, infiniteRepeatable(tween(7000, easing = LinearEasing)), label = "varre") ?: parado
    val cantos = inf?.animateFloat(0f, 1f, infiniteRepeatable(tween(1500), RepeatMode.Reverse), label = "cantos") ?: parado
    Column(Modifier.fillMaxWidth(0.96f).widthIn(max = 440.dp)
        .graphicsLayer { scaleY = 0.03f + 0.97f * abre; scaleX = 0.3f + 0.7f * fase(abre, 0f, 0.45f); alpha = fase(t, 0f, 0.15f) }
        .shadow(16.dp, Moldura, ambientColor = c.ac, spotColor = c.ac)
        .clip(Moldura)
        .drawBehind { fundoSis(c) }
        .border(BorderStroke(1.5.dp, Brush.linearGradient(listOf(c.hi, c.ln2, c.ln2, c.hi))), Moldura)
        .drawWithContent {
            drawContent()
            cantosSis(c, if (brilho) cantos.value else 0f)
            if (brilho) { luzNaBorda(c, volta.value); faixaVarrendo(c, varre.value) }
        }
        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)) {
        if (titulo.isNullOrBlank()) Spacer(Modifier.height(14.dp)) else CabecalhoSis(titulo, c)
        conteudo()
    }
}

private fun DrawScope.fundoSis(c: CoresSis) {
    drawRect(c.bg)
    val passo = 22.dp.toPx(); val cor = c.ac.copy(alpha = 0.07f)
    var x = 0f
    while (x < size.width) { drawLine(cor, Offset(x, 0f), Offset(x, size.height), 1f); x += passo }
    var y = 0f
    while (y < size.height) { drawLine(cor, Offset(0f, y), Offset(size.width, y), 1f); y += passo }
    drawRect(Brush.radialGradient(listOf(c.ac.copy(alpha = 0.24f), Color.Transparent), center = Offset(size.width / 2, 0f), radius = size.width * 0.7f))
    drawRect(Brush.radialGradient(listOf(c.ac.copy(alpha = 0.10f), Color.Transparent), center = Offset(size.width / 2, size.height), radius = size.width * 0.5f))
}

private fun DrawScope.cantosSis(c: CoresSis, p: Float) {
    val m = 7.dp.toPx() - p * 2.dp.toPx(); val l = 12.dp.toPx(); val w = 2.dp.toPx(); val cor = c.hi.copy(alpha = 1f - 0.45f * p)
    val W = size.width; val H = size.height
    drawLine(cor, Offset(m, m), Offset(m + l, m), w); drawLine(cor, Offset(m, m), Offset(m, m + l), w)
    drawLine(cor, Offset(W - m, m), Offset(W - m - l, m), w); drawLine(cor, Offset(W - m, m), Offset(W - m, m + l), w)
    drawLine(cor, Offset(m, H - m), Offset(m + l, H - m), w); drawLine(cor, Offset(m, H - m), Offset(m, H - m - l), w)
    drawLine(cor, Offset(W - m, H - m), Offset(W - m - l, H - m), w); drawLine(cor, Offset(W - m, H - m), Offset(W - m, H - m - l), w)
}

/** Luz que percorre a moldura. */
private fun DrawScope.luzNaBorda(c: CoresSis, f: Float) {
    val caminho = (Moldura.createOutline(size, layoutDirection, this) as? Outline.Generic)?.path ?: return
    val pm = PathMeasure(); pm.setPath(caminho, true)
    val total = pm.length
    if (total <= 0f) return
    val ini = f * total; val comp = total * 0.12f
    val seg = Path()
    if (ini + comp <= total) pm.getSegment(ini, ini + comp, seg, true)
    else { pm.getSegment(ini, total, seg, true); pm.getSegment(0f, ini + comp - total, seg, true) }
    drawPath(seg, c.ac.copy(alpha = 0.45f), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
    drawPath(seg, Color.White, style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round))
}

private fun DrawScope.faixaVarrendo(c: CoresSis, f: Float) {
    val h = size.height * 0.45f; val y = f * size.height
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, c.ac.copy(alpha = 0.13f), Color.Transparent), startY = y, endY = y + h), topLeft = Offset(0f, y), size = Size(size.width, h))
}

// ───────── peças ─────────

@Composable
private fun Losango(c: CoresSis, tam: Dp = 6.dp) {
    Box(Modifier.size(tam).graphicsLayer { rotationZ = 45f }.background(c.ac))
}

@Composable
private fun CabecalhoSis(t: String, c: CoresSis) {
    Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, c.ac))))
        Spacer(Modifier.width(8.dp)); Losango(c)
        Text(t.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 4.sp, color = c.hi, maxLines = 1, overflow = TextOverflow.Ellipsis,
            style = TextStyle(shadow = Shadow(c.ac, blurRadius = 14f)), modifier = Modifier.padding(horizontal = 9.dp))
        Losango(c); Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(c.ac, Color.Transparent))))
    }
    Box(Modifier.fillMaxWidth().height(5.dp).drawBehind {
        drawLine(c.ln, Offset(0f, 0f), Offset(size.width, 0f), 1f); drawLine(c.ln2, Offset(0f, size.height), Offset(size.width, size.height), 1f)
    })
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun DivisorSis(t: String, c: CoresSis) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, c.ln))))
        Text(t.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, letterSpacing = 3.sp, color = c.mut, modifier = Modifier.padding(horizontal = 10.dp))
        Box(Modifier.weight(1f).height(1.dp).background(Brush.horizontalGradient(listOf(c.ln, Color.Transparent))))
    }
}

@Composable
private fun NomeSis(t: String, c: CoresSis, tam: Int = 27, centro: Boolean = false) {
    Text(t, fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = tam.sp, lineHeight = (tam + 4).sp, color = Color.White,
        textAlign = if (centro) TextAlign.Center else TextAlign.Start, modifier = if (centro) Modifier.fillMaxWidth() else Modifier,
        style = TextStyle(shadow = Shadow(c.ac.copy(alpha = 0.7f), blurRadius = 18f)))
}

@Composable
private fun Chamada(t: String, c: CoresSis, cor: Color = c.mut) {
    Text(t.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 4.sp, color = cor, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipsSis(ts: List<String>, c: CoresSis, centro: Boolean = false) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, if (centro) Alignment.CenterHorizontally else Alignment.Start), verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = if (centro) Modifier.fillMaxWidth() else Modifier) {
        ts.forEach { t ->
            val ic = when { Fx.chave(t).let { "moeda" in it || "prata" in it || "ouro" in it } -> IconeSis.moeda; Fx.chave(t).let { "xp" in it || "exp" in it } -> IconeSis.xp
                Fx.chave(t).let { "caixa" in it || "bau" in it } -> IconeSis.presente; else -> null }
            Row(Modifier.clip(ParaleloChip).background(c.ac.copy(alpha = 0.10f)).border(1.dp, c.ln, ParaleloChip).padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically) {
                if (ic != null) { Icon(ic, null, tint = c.hi, modifier = Modifier.size(13.dp)); Spacer(Modifier.width(5.dp)) }
                Text(t.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, color = corRaridade(t.substringAfterLast(' ')) ?: c.hi)
            }
        }
    }
}

@Composable
private fun LosangoIcone(iv: ImageVector, c: CoresSis, tam: Dp = 26.dp, cor: Color = c.hi) {
    Box(Modifier.padding(3.dp).size(tam).graphicsLayer { rotationZ = 45f }.border(1.dp, c.ln).background(c.bg), contentAlignment = Alignment.Center) {
        Icon(iv, null, tint = cor, modifier = Modifier.size(tam * 0.54f).graphicsLayer { rotationZ = -45f })
    }
}

@Composable
private fun HexSis(c: CoresSis, largura: Dp = 66.dp, conteudo: @Composable BoxScope.() -> Unit) {
    Box(Modifier.size(largura, largura * 1.12f).clip(Hexagono).background(Brush.linearGradient(listOf(c.hi, c.ac))).padding(2.dp).clip(Hexagono)
        .background(Brush.radialGradient(listOf(lerp(c.bg, c.ac, 0.4f), c.bg))), contentAlignment = Alignment.Center, content = conteudo)
}

@Composable
private fun IconeRaridade(iv: ImageVector, cor: Color, c: CoresSis, tam: Dp = 46.dp) {
    Box(Modifier.size(tam).border(1.dp, cor).background(c.bg).background(Brush.radialGradient(listOf(cor.copy(alpha = 0.38f), Color.Transparent))),
        contentAlignment = Alignment.Center) { Icon(iv, null, tint = Color.White, modifier = Modifier.size(tam * 0.52f)) }
}

private fun Modifier.linhaTracejada(c: CoresSis) = drawBehind {
    drawLine(c.ln2, Offset(0f, size.height), Offset(size.width, size.height), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
}

@Composable
private fun BarraSis(rot: String, v: Float, max: Float, corBarra: Color, c: CoresSis, k: Float, icone: ImageVector?) {
    val frac = (v / max.coerceAtLeast(1f)).coerceIn(0f, 1f) * suave(k)
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icone != null) { Icon(icone, null, tint = corBarra, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(7.dp)) }
            Text(rot.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, letterSpacing = 2.sp, color = c.mut, modifier = Modifier.weight(1f), maxLines = 1)
            Text(fmtSis(v * suave(k)), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.ink)
            Text(" / " + fmtSis(max), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.mut)
        }
        Box(Modifier.padding(top = 6.dp, bottom = 12.dp).fillMaxWidth().height(12.dp).clip(ParaleloBarra)
            .background(lerp(Color(0xFF05070C), c.ac, 0.08f)).border(1.dp, c.ln2, ParaleloBarra)
            .drawWithContent {
                val w = size.width * frac
                if (w > 0f) {
                    drawRect(Brush.horizontalGradient(listOf(lerp(Color.Black, corBarra, 0.45f), corBarra), endX = w), size = Size(w, size.height))
                    drawRect(Color.White.copy(alpha = 0.22f), size = Size(w, size.height / 2))
                }
                for (i in 1..9) { val x = size.width * i / 10f; drawLine(Color.Black.copy(alpha = 0.6f), Offset(x, 0f), Offset(x, size.height), 1.dp.toPx()) }
            })
    }
}

private fun corDaBarra(rot: String, c: CoresSis): Color = when (Fx.chave(rot).substringAfterLast(' ').trimEnd(':')) {
    "hp", "vida", "pv" -> SisHp; "exp", "xp", "experiencia" -> c.hi; else -> c.ac
}
private fun iconeDaBarra(rot: String): ImageVector = when (Fx.chave(rot).substringAfterLast(' ').trimEnd(':')) {
    "hp", "vida", "pv" -> IconeSis.vig; "mp", "mana" -> IconeSis.mp; "exp", "xp", "experiencia" -> IconeSis.xp; else -> IconeSis.agi
}

@Composable
private fun ParSis(rot: String, valor: String, c: CoresSis) {
    val corV = when {
        valor.startsWith("+") -> SisBom
        valor.startsWith("−") || (valor.startsWith("-") && valor.getOrNull(1)?.isDigit() == true) -> SisMal
        else -> corRaridade(valor) ?: c.ink
    }
    if (valor.length > 24) Column(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 6.dp)) {
        Text(rot, color = c.mut, fontFamily = FonteUi, fontSize = 14.sp)
        Text(valor, color = corV, fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    } else Row(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(rot, color = c.mut, fontFamily = FonteUi, fontSize = 15.sp, modifier = Modifier.widthIn(max = 190.dp))
        Spacer(Modifier.width(10.dp))
        Text(valor, color = corV, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 16.sp, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun TarefaSis(feito: Boolean, texto: String, c: CoresSis) {
    val prog = RX_PROGRESSO.find(texto)
    val t = if (prog != null) texto.substring(0, prog.range.first) else texto
    Row(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(16.dp).border(1.dp, if (feito) SisBom else c.ln).background(if (feito) SisBom.copy(alpha = 0.15f) else Color.Transparent), contentAlignment = Alignment.Center) {
            if (feito) Icon(IconeSis.check, null, tint = SisBom, modifier = Modifier.size(12.dp))
        }
        Text(t, color = if (feito) c.mut else c.ink, fontFamily = FonteUi, fontSize = 16.sp, modifier = Modifier.padding(start = 10.dp).weight(1f))
        if (prog != null) Text(prog.groupValues[1].trim(), color = c.hi, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
private fun CaixaSis(t: String, c: CoresSis, centro: Boolean = false, serifa: Boolean = false, italico: Boolean = false) {
    Text(t, fontFamily = if (serifa) FonteNome else FonteUi, fontWeight = if (serifa) FontWeight.SemiBold else FontWeight.Medium, fontSize = if (serifa) 17.sp else 16.sp,
        lineHeight = 22.sp, fontStyle = if (italico) FontStyle.Italic else null, color = if (italico) c.mut else c.ink.copy(alpha = 0.92f),
        textAlign = if (centro) TextAlign.Center else TextAlign.Start,
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp).background(c.ac.copy(alpha = 0.07f)).drawBehind {
            val l = 10.dp.toPx(); val w = 1.dp.toPx()
            drawLine(c.hi, Offset(0f, 0f), Offset(l, 0f), w); drawLine(c.hi, Offset(0f, 0f), Offset(0f, l), w)
            drawLine(c.hi, Offset(size.width, size.height), Offset(size.width - l, size.height), w); drawLine(c.hi, Offset(size.width, size.height), Offset(size.width, size.height - l), w)
        }.padding(horizontal = 14.dp, vertical = 12.dp))
}

@Composable
private fun PerigoSis(t: String) {
    val rot = t.substringBefore(':', "")
    Row(Modifier.fillMaxWidth().padding(top = 12.dp).border(1.dp, SisMal.copy(alpha = 0.5f)).background(SisMal.copy(alpha = 0.10f)).padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(IconeSis.aviso, null, tint = SisMal, modifier = Modifier.size(16.dp))
        Text(buildAnnotatedString {
            if (rot.isNotEmpty()) { append("$rot: "); withStyle(SpanStyle(color = SisMal, fontWeight = FontWeight.Bold)) { append(t.substringAfter(':').trim()) } } else append(t)
        }, color = Color(0xFFFFC2C8), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun BotoesSis(bs: List<String>, c: CoresSis) {
    if (bs.isEmpty()) return
    Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        bs.forEachIndexed { i, b ->
            Text(b.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 3.sp, textAlign = TextAlign.Center,
                color = if (i == 0) c.bg else c.hi, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).clip(BotaoForma).then(if (i == 0) Modifier.background(Brush.verticalGradient(listOf(c.hi, c.ac)))
                else Modifier.background(c.ac.copy(alpha = 0.08f)).border(1.dp, c.ln, BotaoForma)).padding(vertical = 10.dp))
        }
    }
}

@Composable
private fun RodapeSis(rot: String, valor: String, c: CoresSis) {
    Row(Modifier.fillMaxWidth().padding(top = 14.dp).drawBehind {
        drawLine(c.ln2, Offset(0f, 0f), Offset(size.width, 0f), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
    }.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(rot.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 1.5.sp, color = c.mut, modifier = Modifier.weight(1f))
        Text(valor, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = c.hi)
    }
}

@Composable
private fun <T> Grade(itens: List<T>, colunas: Int, espaco: Dp = 6.dp, celula: @Composable (T, Modifier) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(espaco)) {
        itens.chunked(colunas).forEach { linha ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(espaco)) {
                linha.forEach { celula(it, Modifier.weight(1f).fillMaxHeight()) }
                repeat(colunas - linha.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Cada linha entra um pouco depois da anterior. */
@Composable
private fun Aparece(i: Int, total: Int, t: Float, conteudo: @Composable () -> Unit) {
    val ini = 0.3f + i * 0.6f / total.coerceAtLeast(1)
    val k = suave(fase(t, ini, ini + 0.2f))
    Box(Modifier.fillMaxWidth().graphicsLayer { alpha = k; translationX = (1 - k) * -14.dp.toPx() }) { conteudo() }
}

@Composable
private fun LinhaGenerica(s: String, c: CoresSis, k: Float, sozinha: Boolean) {
    when (val l = lerLinhaRpg(s)) {
        is LinhaRpg.Barra -> BarraSis(l.rot, l.v, l.max, corDaBarra(l.rot, c), c, k, iconeDaBarra(l.rot))
        is LinhaRpg.Check -> TarefaSis(l.feito, l.t, c)
        is LinhaRpg.Par -> ParSis(l.rot, l.valor, c)
        is LinhaRpg.Pos -> Row(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            val m = when (l.n) { 1 -> Color(0xFFFFC94D); 2 -> Color(0xFFD6D3E0); 3 -> Color(0xFFD69A6A); else -> c.mut }
            Box(Modifier.size(24.dp).clip(CircleShape).border(1.dp, m, CircleShape).background(m.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Text("${l.n}", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = m)
            }
            Text(l.t, fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = if (l.n == 1) Color(0xFFFFC94D) else c.ink, modifier = Modifier.padding(start = 10.dp))
        }
        is LinhaRpg.Txt -> if (s.length > 70) CaixaSis(s, c) else Text(destaque(s, c.hi), fontFamily = FonteUi, fontWeight = FontWeight.Medium, fontSize = 17.sp, lineHeight = 23.sp,
            color = c.ink, textAlign = if (sozinha) TextAlign.Center else TextAlign.Start, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp))
    }
}

// ───────── janelas ─────────

@Composable
private fun JanGenerica(titulo: String, campos: List<String>, c: CoresSis, vez: Int, comNome: Boolean) {
    val cs = espalhar(campos)
    val t = progresso(vez, 700 + cs.size * 220)
    val nome = cs.firstOrNull()?.takeIf { comNome && lerLinhaRpg(it) is LinhaRpg.Txt && it.length <= 40 }
    val resto = if (nome != null) cs.drop(1) else cs
    MolduraSis(c, titulo, vez) {
        if (nome != null) NomeSis(nome, c, 25, centro = true)
        resto.forEachIndexed { i, s -> Aparece(i, resto.size, t) { LinhaGenerica(s, c, fase(t, 0.3f + i * 0.6f / resto.size, 1f), sozinha = resto.size == 1) } }
    }
}

@Composable
private fun JanStatus(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val cs = espalhar(campos)
    val t = progresso(vez, 1400)
    val nome = cs.firstOrNull()?.takeIf { lerLinhaRpg(it) is LinhaRpg.Txt && RX_NIVEL.find(it) == null && it.length <= 40 }
    var nivel: String? = null; var classe: String? = null; var pontos: String? = null
    val barras = ArrayList<LinhaRpg.Barra>(); val atrib = ArrayList<Triple<String, String, String?>>(); val chips = ArrayList<String>(); val outros = ArrayList<String>()
    (if (nome != null) cs.drop(1) else cs).forEach { s ->
        val nv = RX_NIVEL.find(s); val at = RX_ATRIB.find(s)
        when {
            nv != null -> nivel = nv.groupValues[2]
            at != null -> atrib.add(Triple(at.groupValues[1], at.groupValues[2], at.groupValues[3].removePrefix("+").ifEmpty { null }))
            else -> when (val l = lerLinhaRpg(s)) {
                is LinhaRpg.Barra -> barras.add(l)
                is LinhaRpg.Par -> when (Fx.chave(l.rot)) {
                    "classe", "titulo", "profissao", "cargo" -> classe = l.valor
                    "pontos livres", "pontos", "pontos de atributo" -> pontos = l.valor
                    "nivel", "nv", "lv", "level" -> nivel = l.valor
                    "rank", "grau" -> chips.add("Rank " + l.valor)
                    else -> outros.add(s)
                }
                is LinhaRpg.Txt -> if (s.length <= 18) chips.add(s) else outros.add(s)
                else -> outros.add(s)
            }
        }
    }
    MolduraSis(c, titulo, vez) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (nivel != null) {
                HexSis(c) { Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(nivel ?: "", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = c.ink, style = TextStyle(shadow = Shadow(c.ac, blurRadius = 14f)))
                    Text("NÍVEL", fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, letterSpacing = 2.sp, color = c.hi)
                } }
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                if (nome != null) NomeSis(nome, c)
                classe?.let { Text(it, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) }
                if (chips.isNotEmpty()) ChipsSis(chips, c)
            }
        }
        if (barras.isNotEmpty()) {
            DivisorSis("Vitalidade", c)
            barras.forEachIndexed { i, b -> BarraSis(b.rot, b.v, b.max, corDaBarra(b.rot, c), c, fase(t, 0.25f + i * 0.1f, 0.75f + i * 0.1f), iconeDaBarra(b.rot)) }
        }
        if (atrib.isNotEmpty()) {
            DivisorSis("Atributos", c)
            Grade(atrib, 2, 8.dp) { (s, v, g), m -> AtributoSis(s, v, g, c, m) }
        }
        outros.forEach { LinhaGenerica(it, c, t, sozinha = false) }
        pontos?.let { RodapeSis("Pontos livres", it, c) }
    }
}

@Composable
private fun AtributoSis(sigla: String, valor: String, ganho: String?, c: CoresSis, modifier: Modifier) {
    Row(modifier.background(Brush.horizontalGradient(listOf(c.ac.copy(alpha = 0.12f), Color.Transparent))).border(1.dp, c.ln2).padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        LosangoIcone(IconeSis.deAtributo(sigla), c)
        Column(Modifier.padding(start = 8.dp).weight(1f)) {
            Text("${sigla.uppercase()} · ${NOMES_ATRIB[sigla.uppercase()] ?: sigla}", fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.sp,
                color = c.mut, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(valor, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = c.ink)
        }
        if (ganho != null) Text("▲ $ganho", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = SisBom)
    }
}

/** Nova habilidade e classe nova: hexágono com ícone, nome, etiquetas, detalhes e descrição. */
@Composable
private fun JanSkill(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val nome = campos.firstOrNull().orEmpty()
    var sub: String? = null
    val chips = ArrayList<String>(); val pares = ArrayList<LinhaRpg.Par>(); val textos = ArrayList<String>()
    campos.drop(1).forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            l is LinhaRpg.Par && Fx.chave(l.rot) in setOf("rank", "grau", "raridade", "tipo") -> chips.add(if (Fx.chave(l.rot) == "rank") "Rank ${l.valor}" else l.valor)
            l is LinhaRpg.Par -> pares.add(l)
            sub == null && s.length <= 34 && ('·' in s || Regex("lv\\.?\\s*\\d", RegexOption.IGNORE_CASE).containsMatchIn(s)) -> sub = s
            s.length <= 16 -> chips.add(s)
            else -> textos.add(s)
        }
    }
    val classe = "CLASSE" in titulo.uppercase()
    MolduraSis(c, titulo, vez) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            HexSis(c) { Icon(if (classe) IconeSis.sobe else IconeSis.deItem(nome).takeIf { it != IconeSis.bolsa } ?: IconeSis.passo, null, tint = c.hi, modifier = Modifier.size(30.dp)) }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                NomeSis(nome, c)
                sub?.let { Text(it, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, modifier = Modifier.padding(top = 2.dp, bottom = 6.dp)) }
                if (chips.isNotEmpty()) ChipsSis(chips, c)
            }
        }
        if (pares.isNotEmpty()) {
            DivisorSis("Detalhes", c)
            Grade(pares, 2) { p, m -> InfoSis(p.rot, p.valor, c, m) }
        }
        textos.forEach { CaixaSis(it, c) }
    }
}

@Composable
private fun InfoSis(rot: String, valor: String, c: CoresSis, modifier: Modifier, corValor: Color = c.ink) {
    val ic = when (Fx.chave(rot)) {
        "custo", "mana", "mp" -> IconeSis.mp; "recarga", "tempo", "duracao", "cooldown" -> IconeSis.relogio; "alcance", "distancia" -> IconeSis.alcance
        "rank", "grau" -> IconeSis.sor; "andares", "andar" -> IconeSis.sobe; "tipo" -> IconeSis.chave; "nivel rec.", "nivel recomendado", "nivel" -> IconeSis.aviso
        else -> IconeSis.xp
    }
    Row(modifier.border(1.dp, c.ln2).background(c.ac.copy(alpha = 0.06f)).padding(horizontal = 9.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(ic, null, tint = c.hi, modifier = Modifier.size(15.dp))
        Text(rot, fontFamily = FonteUi, fontSize = 13.sp, color = c.mut, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 6.dp).weight(1f))
        Text(valor, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = corValor, maxLines = 1, modifier = Modifier.widthIn(max = 110.dp).padding(start = 4.dp))
    }
}

@Composable
private fun AneisSis(c: CoresSis, modifier: Modifier, giro: Float) {
    Canvas(modifier) {
        val r = size.minDimension / 2
        rotate(giro * 360f) {
            drawCircle(c.ac, r * 0.92f, style = Stroke(1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.04f, r * 0.08f))))
            drawCircle(c.ac.copy(alpha = 0.7f), r * 0.76f, style = Stroke(2f))
            drawCircle(c.ac.copy(alpha = 0.6f), r * 0.6f, style = Stroke(1.2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(r * 0.2f, r * 0.06f))))
            for (k in 0 until 8) {
                val a = k * PI.toFloat() / 4; val r1 = if (k % 2 == 0) r * 0.84f else r * 0.88f
                drawLine(c.ac, Offset(center.x + cos(a) * r1, center.y + sin(a) * r1), Offset(center.x + cos(a) * r, center.y + sin(a) * r), 2f)
            }
        }
    }
}

@Composable
private fun giroSis(ms: Int = 26000): Float {
    if (!brilhoSistemaLigado()) return 0f
    val inf = rememberInfiniteTransition(label = "giro")
    return inf.animateFloat(0f, 1f, infiniteRepeatable(tween(ms, easing = LinearEasing)), label = "giro").value
}

@Composable
private fun JanLevelUp(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 1800)
    var de = ""; var para = ""
    val ganhos = ArrayList<Pair<String, String>>(); val oks = ArrayList<String>()
    campos.forEach { s ->
        val nv = RX_NIVEL.find(s.trim())
        when {
            "→" in s || "->" in s -> { val (a, b) = s.split("→", "->").let { it[0] to it.getOrElse(1) { "" } }; de = a.filter { it.isDigit() }; para = b.filter { it.isDigit() } }
            nv != null && para.isEmpty() -> para = nv.groupValues[2]
            RX_GANHO.find(s.trim()) != null -> RX_GANHO.find(s.trim())!!.let { ganhos.add(it.groupValues[1].trim().trimEnd(':') to it.groupValues[2]) }
            else -> oks.add(s)
        }
    }
    val giro = giroSis()
    MolduraSis(c, titulo, vez) {
        Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
            ParticulasSubindo(c, Modifier.fillMaxSize())
            AneisSis(c, Modifier.size(150.dp), giro)
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.graphicsLayer { val k = suave(fase(t, 0.2f, 0.6f)); alpha = k; scaleX = 1.4f - 0.4f * k; scaleY = scaleX }) {
                if (de.isNotEmpty()) Text("$de  ›  ", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = c.mut)
                Text(para.ifEmpty { "↑" }, fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = 66.sp, color = Color.White, style = TextStyle(shadow = Shadow(c.ac, blurRadius = 26f)))
            }
        }
        Chamada("Você subiu de nível", c)
        if (ganhos.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Grade(ganhos, 3) { (r, v), m ->
                Column(m.border(1.dp, c.ln2).background(c.ac.copy(alpha = 0.08f)).padding(vertical = 9.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(r.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, letterSpacing = 1.sp, color = c.mut, textAlign = TextAlign.Center, maxLines = 2)
                    Text(v, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = if (v.startsWith("+")) SisBom else SisMal)
                }
            }
        }
        oks.forEach { o ->
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(IconeSis.check, null, tint = c.hi, modifier = Modifier.size(16.dp))
                Text(o, fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = c.hi, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun ParticulasSubindo(c: CoresSis, modifier: Modifier) {
    if (!brilhoSistemaLigado()) return
    val inf = rememberInfiniteTransition(label = "pt")
    val tempo = inf.animateFloat(0f, 1f, infiniteRepeatable(tween(3000, easing = LinearEasing)), label = "pt")
    Canvas(modifier) {
        for (i in 0 until 12) {
            val d = 0.7f + (i % 4) * 0.2f
            val f = ((tempo.value + i * 0.137f) / d) % 1f
            val x = size.width * (0.08f + i * 0.075f); val y = size.height - 18.dp.toPx() - f * 120.dp.toPx()
            val a = if (f < 0.15f) f / 0.15f else 1f - f
            rotate(45f, Offset(x, y)) { drawRect(c.hi.copy(alpha = a), Offset(x - 2.dp.toPx(), y - 2.dp.toPx()), Size(4.dp.toPx() * (1 - f * 0.7f), 4.dp.toPx() * (1 - f * 0.7f))) }
        }
    }
}

@Composable
private fun JanToast(campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 500 + campos.size * 350)
    MolduraSis(c, null, vez) {
        campos.forEachIndexed { i, s ->
            Aparece(i, campos.size, t) {
                Row(Modifier.fillMaxWidth().then(if (i > 0) Modifier.drawBehind {
                    drawLine(c.ln2, Offset(0f, 0f), Offset(size.width, 0f), 1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
                }.padding(top = 10.dp) else Modifier).padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    LosangoIcone(if (i == 0) IconeSis.sino else IconeSis.xp, c)
                    Text(destaque(s, c.hi), fontFamily = FonteUi, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = c.ink, modifier = Modifier.padding(start = 10.dp).weight(1f))
                    Text("agora", fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = c.mut)
                }
            }
        }
    }
}

@Composable
private fun JanMissao(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val cs = espalhar(campos)
    val t = progresso(vez, 1200)
    val nome = cs.firstOrNull()?.takeIf { lerLinhaRpg(it) is LinhaRpg.Txt && !RX_TEMPO.matches(it.trim()) && cs.size > 1 }
    val tarefas = ArrayList<LinhaRpg.Check>(); val pares = ArrayList<LinhaRpg.Par>(); val textos = ArrayList<String>(); val recompensas = ArrayList<String>()
    var tempo: String? = null; var falha: String? = null
    (if (nome != null) cs.drop(1) else cs).forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            l is LinhaRpg.Check -> tarefas.add(l)
            RX_TEMPO.matches(s.trim()) -> tempo = s.trim()
            l is LinhaRpg.Par && Fx.chave(l.rot).startsWith("tempo") && RX_TEMPO.matches(l.valor.trim()) -> tempo = l.valor.trim()
            l is LinhaRpg.Par && Fx.chave(l.rot).startsWith("recompensa") -> recompensas.addAll(l.valor.split(" · ", ", ", " + ").map { it.trim() }.filter { it.isNotEmpty() })
            l is LinhaRpg.Par && Fx.chave(l.rot).let { it.startsWith("falha") || it.startsWith("penalidade") || it.startsWith("em caso de falha") } -> falha = s
            l is LinhaRpg.Par -> pares.add(l)
            else -> textos.add(s)
        }
    }
    MolduraSis(c, titulo, vez) {
        if (nome != null) Text(nome, fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = 21.sp, lineHeight = 26.sp, color = Color.White, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp))
        textos.forEach { LinhaGenerica(it, c, t, sozinha = cs.size == 1) }
        if (tarefas.isNotEmpty()) {
            DivisorSis("Objetivos", c)
            tarefas.forEachIndexed { i, o -> Aparece(i, tarefas.size, t) { TarefaSis(o.feito, o.t, c) } }
        }
        tempo?.let { TemporizadorSis(it, c) }
        pares.forEach { ParSis(it.rot, it.valor, c) }
        if (recompensas.isNotEmpty()) { DivisorSis("Recompensas", c); ChipsSis(recompensas, c) }
        falha?.let { PerigoSis(it) }
    }
}

@Composable
private fun TemporizadorSis(texto: String, c: CoresSis) {
    val partes = texto.split(':').mapNotNull { it.trim().toIntOrNull() }
    val final = LocalFxFinal.current
    var seg by remember(texto) { mutableLongStateOf(partes.fold(0L) { a, x -> a * 60 + x }) }
    LaunchedEffect(texto) { if (!final) while (seg > 0) { kotlinx.coroutines.delay(1000); seg-- } }
    val nums = if (partes.size >= 3) listOf(seg / 3600, (seg / 60) % 60, seg % 60) else listOf(seg / 60, seg % 60)
    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        nums.forEachIndexed { i, n ->
            if (i > 0) Text(":", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = c.mut)
            Text(n.toString().padStart(2, '0'), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = c.hi, textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(min = 52.dp).border(1.dp, c.ln).background(c.bg).padding(horizontal = 8.dp, vertical = 6.dp))
        }
    }
    Chamada("Tempo restante", c)
}

private fun estrelas(rar: String?): Int = when (rar?.let { Fx.chave(it) }) {
    "comum" -> 1; "incomum" -> 2; "raro", "rara" -> 3; "epico", "epica" -> 4; "lendario", "lendaria", "mitico", "mitica", "unico", "unica", "oculto", "oculta" -> 5; else -> 0
}

@Composable
private fun JanItem(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val (corpo, botoes) = botoesNoFim(campos.drop(1))
    val nome = campos.firstOrNull().orEmpty()
    var rar: String? = null; var tipo: String? = null
    val linhas = ArrayList<String>(); val textos = ArrayList<String>()
    corpo.forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            l is LinhaRpg.Par && Fx.chave(l.rot) in setOf("raridade", "rank", "grau") -> rar = l.valor
            l is LinhaRpg.Par && Fx.chave(l.rot) in setOf("tipo", "categoria", "classe") -> tipo = l.valor
            l !is LinhaRpg.Txt -> linhas.add(s)
            s.length <= 16 && corRaridade(s) != null -> rar = s
            else -> textos.add(s)
        }
    }
    val corR = rar?.let { corRaridade(it) } ?: c.ac
    MolduraSis(c, titulo, vez) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(70.dp).border(1.dp, c.hi).background(c.bg).background(Brush.radialGradient(listOf(corR.copy(alpha = 0.35f), Color.Transparent))).padding(3.dp)
                .border(1.dp, c.ln2), contentAlignment = Alignment.Center) {
                Icon(IconeSis.deItem(nome), null, tint = Color.White, modifier = Modifier.size(38.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                NomeSis(nome, c, 23)
                Text(buildAnnotatedString {
                    tipo?.let { append(it) }
                    if (tipo != null && rar != null) append(" · ")
                    rar?.let { withStyle(SpanStyle(color = corR, fontWeight = FontWeight.Bold)) { append(it) } }
                }, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, modifier = Modifier.padding(top = 2.dp))
                val n = estrelas(rar)
                if (n > 0) Text(buildAnnotatedString { withStyle(SpanStyle(color = c.hi)) { append("★".repeat(n)) }; withStyle(SpanStyle(color = c.ln)) { append("★".repeat(5 - n)) } },
                    fontSize = 14.sp, letterSpacing = 2.sp)
            }
        }
        if (linhas.isNotEmpty()) { DivisorSis("Atributos", c); linhas.forEach { s -> lerLinhaRpg(s).let { l -> if (l is LinhaRpg.Barra) ParSis(l.rot, "${fmtSis(l.v)} / ${fmtSis(l.max)}", c) else LinhaGenerica(s, c, 1f, false) } } }
        textos.forEach { CaixaSis(it, c, italico = true) }
        BotoesSis(botoes, c)
    }
}

@Composable
private fun JanTitulo(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val (corpo, botoes) = botoesNoFim(campos.drop(1))
    val nome = campos.firstOrNull().orEmpty()
    var rar: String? = null
    val efeitos = ArrayList<String>(); val textos = ArrayList<String>()
    corpo.forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            l is LinhaRpg.Par && Fx.chave(l.rot) in setOf("raridade", "rank", "grau") -> rar = l.valor
            l !is LinhaRpg.Txt -> efeitos.add(s)
            else -> textos.add(s)
        }
    }
    val giro = giroSis()
    MolduraSis(c, titulo, vez) {
        Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
            AneisSis(c, Modifier.size(84.dp), giro)
            Icon(IconeSis.coroa, null, tint = Color.White, modifier = Modifier.size(34.dp))
        }
        Text(nome, fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 27.sp, color = Color.White, textAlign = TextAlign.Center,
            style = TextStyle(shadow = Shadow(c.ac, blurRadius = 18f)), modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        rar?.let { Chamada("Raridade · $it", c) }
        textos.forEach { CaixaSis(it, c, centro = true) }
        if (efeitos.isNotEmpty()) { DivisorSis("Efeitos", c); efeitos.forEach { LinhaGenerica(it, c, 1f, false) } }
        BotoesSis(botoes, c)
    }
}

@Composable
private fun JanAlerta(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val (corpo, botoes) = botoesNoFim(campos.drop(1))
    val pulsa = if (brilhoSistemaLigado()) rememberInfiniteTransition(label = "al").animateFloat(1f, 1.12f, infiniteRepeatable(tween(600), RepeatMode.Reverse), label = "al").value else 1f
    MolduraSis(c, titulo, vez, perigo = true) {
        Box(Modifier.fillMaxWidth().padding(vertical = 4.dp), contentAlignment = Alignment.Center) {
            Icon(IconeSis.aviso, null, tint = c.ac, modifier = Modifier.size(46.dp).graphicsLayer { scaleX = pulsa; scaleY = pulsa })
        }
        campos.firstOrNull()?.let {
            Text(it, fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp, color = Color.White, textAlign = TextAlign.Center,
                style = TextStyle(shadow = Shadow(c.ac, blurRadius = 16f)), modifier = Modifier.fillMaxWidth().padding(top = 6.dp))
        }
        corpo.forEach { s -> if (lerLinhaRpg(s) is LinhaRpg.Txt) CaixaSis(s, c, centro = true) else LinhaGenerica(s, c, 1f, false) }
        BotoesSis(botoes, c)
    }
}

// ───────── baú ─────────

private fun DrawScope.bau(cor: Color, abre: Float) {
    val sx = size.width / 100f; val sy = size.height / 86f
    val corpo = lerp(Color(0xFF0A0D15), cor, 0.22f); val banda = lerp(Color.Black, cor, 0.55f)
    drawRoundRect(corpo, Offset(10 * sx, 40 * sy), Size(80 * sx, 40 * sy), CornerRadius(3 * sx))
    drawRoundRect(cor, Offset(10 * sx, 40 * sy), Size(80 * sx, 40 * sy), CornerRadius(3 * sx), style = Stroke(2f))
    drawRect(banda, Offset(22 * sx, 40 * sy), Size(8 * sx, 40 * sy)); drawRect(banda, Offset(70 * sx, 40 * sy), Size(8 * sx, 40 * sy))
    if (abre > 0f) drawOval(Color.White.copy(alpha = 0.95f * abre), Offset(14 * sx, 36 * sy), Size(72 * sx, 12 * sy))
    val tampa = Path().apply {
        moveTo(10 * sx, 40 * sy); lineTo(10 * sx, 30 * sy); quadraticBezierTo(10 * sx, 12 * sy, 50 * sx, 12 * sy); quadraticBezierTo(90 * sx, 12 * sy, 90 * sx, 30 * sy)
        lineTo(90 * sx, 40 * sy); close()
    }
    translate(-4 * sx * abre, -16 * sy * abre) {
        rotate(-30f * abre, Offset(16 * sx, 40 * sy)) {
            drawPath(tampa, corpo); drawPath(tampa, cor, style = Stroke(2f))
            drawRect(banda, Offset(22 * sx, 17 * sy), Size(8 * sx, 23 * sy)); drawRect(banda, Offset(70 * sx, 17 * sy), Size(8 * sx, 23 * sy))
            drawLine(Color.White.copy(alpha = 0.85f), Offset(12 * sx, 40 * sy), Offset(88 * sx, 40 * sy), 2f)
            drawRoundRect(cor, Offset(44 * sx, 34 * sy), Size(12 * sx, 14 * sy), CornerRadius(2 * sx))
        }
    }
}

private fun DrawScope.raios(cor: Color, giro: Float) {
    val r = size.minDimension * 0.62f
    rotate(giro * 360f) {
        for (k in 0 until 18) {
            val a0 = k * 2 * PI.toFloat() / 18; val a1 = a0 + 0.35f
            val p = Path().apply { moveTo(center.x, center.y); lineTo(center.x + cos(a0) * r, center.y + sin(a0) * r); lineTo(center.x + cos(a1) * r, center.y + sin(a1) * r); close() }
            drawPath(p, Brush.radialGradient(listOf(cor.copy(alpha = 0.35f), Color.Transparent), center = center, radius = r))
        }
    }
}

@Composable
private fun JanCaixa(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 3200)
    var rar: String? = null
    val itens = ArrayList<String>(); val textos = ArrayList<String>()
    campos.forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            rar == null && s.length <= 14 && corRaridade(s) != null -> rar = s
            l is LinhaRpg.Par && Fx.chave(l.rot) == "raridade" -> rar = l.valor
            RX_QTD.find(s) != null || " · " in s -> itens.add(s)
            else -> textos.add(s)
        }
    }
    val corR = rar?.let { corRaridade(it) } ?: c.ac
    val abre = suave(fase(t, 0.4f, 0.55f))
    val flash = if (t in 0.4f..0.7f) 1f - fase(t, 0.4f, 0.7f) else 0f
    val giro = giroSis(14000)
    MolduraSis(c, titulo, vez) {
        Box(Modifier.fillMaxWidth().height(178.dp), contentAlignment = Alignment.Center) {
            if (abre > 0f) Canvas(Modifier.size(280.dp)) { raios(corR, giro) }
            Canvas(Modifier.size(132.dp, 112.dp).graphicsLayer { if (t < 0.4f) rotationZ = sin(t * 60f) * 5f * (t / 0.4f) }) { bau(corR, abre) }
            if (flash > 0f) Box(Modifier.matchParentSize().background(Brush.radialGradient(listOf(Color.White.copy(alpha = flash), corR.copy(alpha = flash * 0.6f), Color.Transparent))))
        }
        rar?.let { Chamada("◆ $it ◆", c, corR) }
        if (abre < 1f || itens.isEmpty()) textos.forEach { Text(it, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) }
        if (abre >= 1f && itens.isNotEmpty()) {
            DivisorSis("Você obteve", c)
            itens.forEachIndexed { i, s -> Aparece(i, itens.size, fase(t, 0.5f, 1f)) { RecompensaSis(s, c) } }
        }
    }
}

/** "Núcleo de Mana · Épico ×1", "Moedas ×250", "Título: Mão Firme · Lendário" */
@Composable
private fun RecompensaSis(s: String, c: CoresSis) {
    val qtd = RX_QTD.find(s)
    val semQtd = if (qtd != null) s.substring(0, qtd.range.first).trim() else s
    val partes = semQtd.split(" · ").map { it.trim() }
    val rar = partes.drop(1).firstOrNull { corRaridade(it) != null }
    val nome = partes.first()
    val corR = rar?.let { corRaridade(it) } ?: c.ac
    Row(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRaridade(IconeSis.deItem(nome), corR, c)
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(nome, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink)
            rar?.let { Text(it.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp, color = corR) }
            partes.drop(1).filter { it != rar }.forEach { Text(it, fontFamily = FonteUi, fontSize = 13.sp, color = c.mut) }
        }
        qtd?.let { Text("×" + it.groupValues[1], fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = c.hi) }
    }
}

@Composable
private fun JanCaixas(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    MolduraSis(c, titulo, vez) {
        Grade(campos.filter { RX_QTD.find(it) != null || corRaridade(it.substringBefore(' ')) != null || corRaridade(it.substringAfterLast(' ')) != null }, 2, 8.dp) { s, m ->
            val qtd = RX_QTD.find(s)
            val nome = (if (qtd != null) s.substring(0, qtd.range.first) else s).trim()
            val rar = nome.split(' ').firstOrNull { corRaridade(it) != null }
            val corR = rar?.let { corRaridade(it) } ?: c.ac
            Box(m.border(1.dp, corR.copy(alpha = 0.45f)).background(Brush.radialGradient(listOf(corR.copy(alpha = 0.22f), Color.Transparent))).padding(vertical = 10.dp, horizontal = 6.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(72.dp, 62.dp)) { bau(corR, 0f) }
                    Text(if (Fx.chave(nome).startsWith("caixa")) nome else "Caixa $nome", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = c.ink, textAlign = TextAlign.Center)
                    rar?.let { Text(it.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp, color = corR) }
                }
                qtd?.let { Text("×" + it.groupValues[1], fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = corR, modifier = Modifier.align(Alignment.TopEnd)) }
            }
        }
        campos.filter { RX_QTD.find(it) == null && corRaridade(it.substringBefore(' ')) == null && corRaridade(it.substringAfterLast(' ')) == null }
            .forEach { Text(it, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) }
    }
}

@Composable
private fun JanRecompensas(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 500 + campos.size * 260)
    val (itens, botoes) = botoesNoFim(campos)
    MolduraSis(c, titulo, vez) {
        itens.forEachIndexed { i, s -> Aparece(i, itens.size, t) { RecompensaSis(s, c) } }
        BotoesSis(botoes, c)
    }
}

@Composable
private fun JanEscolha(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 2200)
    data class Carta(val nome: String, val desc: String, val sel: Boolean)
    val cartas = campos.filter { it.isNotBlank() }.map { s0 ->
        val sel = RX_SELECIONADO.find(s0) != null
        val s = RX_SELECIONADO.replace(s0, "")
        val (n, d) = when { ':' in s -> s.substringBefore(':').trim() to s.substringAfter(':').trim(); " · " in s -> s.substringBefore(" · ").trim() to s.substringAfter(" · ").trim(); else -> s.trim() to "" }
        Carta(n, d, sel)
    }
    val alvo = cartas.indexOfFirst { it.sel }
    // o destaque passeia pelas cartas e para na escolhida
    val atual = if (t < 0.75f && cartas.isNotEmpty()) ((t / 0.75f) * cartas.size * 2).toInt() % cartas.size else alvo
    MolduraSis(c, titulo, vez) {
        Text("Só é possível escolher uma.", fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp))
        Grade(cartas, cartas.size.coerceIn(1, 3)) { carta, m ->
            val i = cartas.indexOf(carta)
            val on = i == atual
            Column(m.graphicsLayer { translationY = if (on) -4.dp.toPx() else 0f }.border(1.dp, if (on) c.hi else c.ln2).background(c.ac.copy(alpha = if (on) 0.16f else 0.06f))
                .padding(vertical = 12.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                IconeRaridade(IconeSis.deItem(carta.nome + " " + carta.desc), if (on) c.hi else c.ac, c)
                Text(carta.nome, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 17.sp, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                if (carta.desc.isNotEmpty()) Text(carta.desc, fontFamily = FonteUi, fontSize = 13.sp, lineHeight = 15.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
private fun JanInventario(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 600 + campos.size * 120)
    var capacidade: String? = null
    val itens = ArrayList<String>()
    campos.forEach { s ->
        val l = lerLinhaRpg(s)
        if (l is LinhaRpg.Barra && Fx.chave(l.rot).startsWith("capacidade")) capacidade = "${fmtSis(l.v)} / ${fmtSis(l.max)}"
        else if (l is LinhaRpg.Par && Fx.chave(l.rot).startsWith("capacidade")) capacidade = l.valor
        else itens.add(s)
    }
    val total = maxOf(10, ((itens.size + 4) / 5) * 5)
    MolduraSis(c, titulo, vez) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            listOf("TUDO · ${itens.size}", "ITENS", "OUTROS").forEachIndexed { i, a ->
                Text(a, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp, color = if (i == 0) c.hi else c.mut,
                    modifier = Modifier.border(1.dp, if (i == 0) c.hi else c.ln2).background(if (i == 0) c.ac.copy(alpha = 0.14f) else Color.Transparent).padding(horizontal = 10.dp, vertical = 6.dp))
            }
        }
        Grade((0 until total).toList(), 5) { i, m ->
            val s = itens.getOrNull(i)
            val k = suave(fase(t, 0.2f + i * 0.6f / total, 0.4f + i * 0.6f / total))
            if (s == null) Box(m.aspectRatio(1f).graphicsLayer { alpha = k }.drawBehind {
                drawRect(c.ln2, style = Stroke(1f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f))))
            }) else {
                val qtd = RX_QTD.find(s)
                val nome = (if (qtd != null) s.substring(0, qtd.range.first) else s).trim()
                val rar = nome.split(" · ").drop(1).firstOrNull { corRaridade(it) != null }
                val corR = rar?.let { corRaridade(it) } ?: c.ac
                Box(m.aspectRatio(1f).graphicsLayer { alpha = k; scaleX = 0.7f + 0.3f * k; scaleY = scaleX }.border(1.dp, corR.copy(alpha = 0.55f)).background(c.bg)
                    .background(Brush.radialGradient(listOf(corR.copy(alpha = 0.25f), Color.Transparent))), contentAlignment = Alignment.Center) {
                    Icon(IconeSis.deItem(nome), null, tint = Color.White, modifier = Modifier.fillMaxSize(0.55f))
                    qtd?.let { Text(it.groupValues[1], fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = c.ink, modifier = Modifier.align(Alignment.BottomEnd).padding(end = 3.dp)) }
                }
            }
        }
        if (itens.isNotEmpty()) Text(itens.joinToString(" · ") { s -> RX_QTD.find(s)?.let { q -> s.substring(0, q.range.first).trim() + " ×" + q.groupValues[1] } ?: s },
            fontFamily = FonteUi, fontSize = 13.sp, color = c.mut, modifier = Modifier.padding(top = 10.dp))
        capacidade?.let { RodapeSis("Capacidade", it, c) }
    }
}

@Composable
private fun JanLoja(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 600 + campos.size * 200)
    var saldo: String? = null
    val itens = ArrayList<String>(); val notas = ArrayList<String>()
    campos.forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            l is LinhaRpg.Par && Fx.chave(l.rot).let { it == "saldo" || it == "moedas" || it == "dinheiro" } -> saldo = l.valor
            " · " in s -> itens.add(s)
            else -> notas.add(s)
        }
    }
    MolduraSis(c, titulo, vez) {
        saldo?.let { v ->
            Row(Modifier.fillMaxWidth().border(1.dp, c.ln).background(c.ac.copy(alpha = 0.10f)).padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("SALDO", fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 1.5.sp, color = c.mut, modifier = Modifier.weight(1f))
                Icon(IconeSis.moeda, null, tint = c.hi, modifier = Modifier.size(16.dp))
                Text(v, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = c.hi, modifier = Modifier.padding(start = 6.dp))
            }
        }
        itens.forEachIndexed { i, s -> Aparece(i, itens.size, t) { ProdutoSis(s, c) } }
        notas.forEach { Text(it, fontFamily = FonteUi, fontSize = 14.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) }
    }
}

/** "Poção de Vida · Recupera 50 HP · 120" (o último pedaço com número é o preço; "Esgotado" apaga o item). */
@Composable
private fun ProdutoSis(s: String, c: CoresSis) {
    val partes = s.split(" · ").map { it.trim() }
    val preco = partes.drop(1).lastOrNull { p -> p.any { it.isDigit() } }
    val desc = partes.drop(1).filter { it != preco }.joinToString(" · ")
    val esgotado = "esgotado" in Fx.chave(s)
    val rar = partes.drop(1).firstOrNull { corRaridade(it) != null }
    Row(Modifier.fillMaxWidth().graphicsLayer { alpha = if (esgotado) 0.45f else 1f }.linhaTracejada(c).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconeRaridade(IconeSis.deItem(partes.first()), rar?.let { corRaridade(it) } ?: c.ac, c)
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(partes.first(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink)
            if (desc.isNotEmpty()) Text(desc, fontFamily = FonteUi, fontSize = 14.sp, color = c.mut)
        }
        if (preco != null) Row(Modifier.clip(ParaleloChip).border(1.dp, c.ln, ParaleloChip).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(IconeSis.moeda, null, tint = c.hi, modifier = Modifier.size(13.dp))
            Text(preco.filter { it.isDigit() || it == '.' || it == ',' }.ifEmpty { preco }, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.hi, modifier = Modifier.padding(start = 4.dp))
        }
    }
}

/** "Passo Sombrio · Ativa · Lv.1 · 20%" */
@Composable
private fun JanHabilidades(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 600 + campos.size * 220)
    val ativas = campos.count { "ativa" in Fx.chave(it) }; val passivas = campos.count { "passiva" in Fx.chave(it) }
    MolduraSis(c, titulo, vez) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(bottom = 6.dp)) {
            listOf("TODAS · ${campos.size}", "ATIVAS · $ativas", "PASSIVAS · $passivas").forEachIndexed { i, a ->
                Text(a, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp, color = if (i == 0) c.hi else c.mut,
                    modifier = Modifier.border(1.dp, if (i == 0) c.hi else c.ln2).background(if (i == 0) c.ac.copy(alpha = 0.14f) else Color.Transparent).padding(horizontal = 8.dp, vertical = 6.dp))
            }
        }
        campos.forEachIndexed { i, s ->
            val ps = s.split(" · ").map { it.trim() }
            val tipo = ps.drop(1).firstOrNull { Fx.chave(it) in setOf("ativa", "passiva", "ativo", "passivo") }
            val lv = ps.drop(1).firstOrNull { Regex("^(lv|nv|nivel)\\.?\\s*", RegexOption.IGNORE_CASE).containsMatchIn(Fx.chave(it)) }
            val pct = ps.drop(1).firstOrNull { it.endsWith("%") || Fx.chave(it) == "max" }
            val frac = when { pct == null -> 0f; Fx.chave(pct) == "max" || "max" in Fx.chave(lv ?: "") -> 1f; else -> (pct.filter { it.isDigit() }.toFloatOrNull() ?: 0f) / 100f }
            Aparece(i, campos.size, t) {
                Column(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 9.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LosangoIcone(IconeSis.deItem(ps.first()).takeIf { it != IconeSis.bolsa } ?: IconeSis.passo, c)
                        Text(ps.first(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink, modifier = Modifier.padding(start = 10.dp))
                        tipo?.let { Text(it.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.5.sp, color = c.mut, modifier = Modifier.padding(start = 6.dp)) }
                        Spacer(Modifier.weight(1f))
                        (lv ?: if (pct != null && Fx.chave(pct) == "max") "Lv.MAX" else null)?.let { Text(it, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.hi) }
                    }
                    if (pct != null || lv != null) Box(Modifier.padding(start = 44.dp, top = 4.dp).fillMaxWidth().height(5.dp).clip(ParaleloBarra).background(lerp(Color(0xFF05070C), c.ac, 0.08f))) {
                        Box(Modifier.fillMaxHeight().fillMaxWidth(frac * suave(fase(t, 0.3f, 1f))).background(Brush.horizontalGradient(listOf(lerp(Color.Black, c.ac, 0.45f), c.ac))))
                    }
                }
            }
        }
    }
}

@Composable
private fun JanEvolucao(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 1600)
    var seta: String? = null
    val reqs = ArrayList<LinhaRpg.Check>(); val caminhos = ArrayList<Pair<String, String>>(); val linhas = ArrayList<String>(); val textos = ArrayList<String>()
    campos.forEach { s ->
        val l = lerLinhaRpg(s)
        when {
            seta == null && ("→" in s || "->" in s) -> seta = s
            l is LinhaRpg.Check -> reqs.add(l)
            l is LinhaRpg.Par && RX_ATRIB.find(s) == null && !l.valor.first().isDigit() && l.valor.first() !in "+−-" -> caminhos.add(l.rot to l.valor)
            l !is LinhaRpg.Txt -> linhas.add(s)
            else -> textos.add(s)
        }
    }
    val (de, para) = (seta ?: "").split("→", "->").map { it.trim() }.let { it.getOrElse(0) { "" } to it.getOrElse(1) { "" } }
    val chevron = if (brilhoSistemaLigado()) rememberInfiniteTransition(label = "chev").animateFloat(0f, 1f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "chev").value else 0.5f
    MolduraSis(c, titulo, vez) {
        if (seta != null) {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                HexSis(c, 72.dp) { Icon(IconeSis.deItem(de).takeIf { it != IconeSis.bolsa } ?: IconeSis.bolsa, null, tint = c.hi, modifier = Modifier.size(30.dp)) }
                Row(Modifier.padding(horizontal = 10.dp)) {
                    for (i in 0..2) Text("›", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = c.hi.copy(alpha = 0.25f + 0.75f * sin(((chevron - i * 0.17f + 1f) % 1f) * PI.toFloat()).coerceAtLeast(0f)))
                }
                HexSis(c, 72.dp) {
                    if ("oculta" in Fx.chave(para) || "?" in para) Text("?", fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = c.ink)
                    else Icon(IconeSis.deItem(para).takeIf { it != IconeSis.bolsa } ?: IconeSis.sobe, null, tint = c.hi, modifier = Modifier.size(30.dp))
                }
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Text(de, fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.mut, modifier = Modifier.weight(1f))
                Text(para, fontFamily = FonteUi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = c.mut, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
        }
        if (reqs.isNotEmpty()) { DivisorSis("Requisitos", c); reqs.forEachIndexed { i, r -> Aparece(i, reqs.size, t) { TarefaSis(r.feito, r.t, c) } } }
        if (linhas.isNotEmpty()) { DivisorSis("Atributos", c); linhas.forEach { LinhaGenerica(it, c, t, false) } }
        if (caminhos.isNotEmpty()) {
            DivisorSis("Caminhos", c)
            Grade(caminhos, 2) { (n, d), m ->
                val i = caminhos.indexOfFirst { it.first == n }
                val sel = i == 0
                Column(m.graphicsLayer { translationY = if (sel) -4.dp.toPx() else 0f }.border(1.dp, if (sel) c.hi else c.ln2).background(c.ac.copy(alpha = if (sel) 0.14f else 0.06f))
                    .padding(vertical = 12.dp, horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    IconeRaridade(IconeSis.deItem(n + " " + d).takeIf { it != IconeSis.bolsa } ?: IconeSis.passo, if (sel) c.hi else c.ac, c)
                    Text(n, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp))
                    Text(d, fontFamily = FonteUi, fontSize = 13.sp, color = c.mut, textAlign = TextAlign.Center)
                }
            }
        }
        textos.forEach { CaixaSis(it, c) }
    }
}

/** "Sangramento · −2 HP por segundo · 00:18" por campo, ou um estado só: Envenenado | −5 HP por segundo | Duração: 30 s */
@Composable
private fun JanCondicao(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val t = progresso(vez, 600 + campos.size * 250)
    data class Estado(val nome: String, val desc: String, val tempo: String)
    val estados = ArrayList<Estado>(); val notas = ArrayList<String>()
    if (campos.any { " · " in it }) campos.forEach { s ->
        if (" · " in s) { val ps = s.split(" · ").map { it.trim() }; estados.add(Estado(ps[0], ps.getOrElse(1) { "" }, ps.getOrElse(2) { "" })) } else notas.add(s)
    } else if (campos.isNotEmpty()) {
        val tempo = campos.drop(1).firstNotNullOfOrNull { s -> (lerLinhaRpg(s) as? LinhaRpg.Par)?.takeIf { Fx.chave(it.rot).let { r -> r.startsWith("dura") || r.startsWith("tempo") } }?.valor }
        val desc = campos.drop(1).filter { s -> (lerLinhaRpg(s) as? LinhaRpg.Par)?.let { Fx.chave(it.rot).let { r -> r.startsWith("dura") || r.startsWith("tempo") } } != true }
        estados.add(Estado(campos[0], desc.firstOrNull().orEmpty(), tempo.orEmpty())); notas.addAll(desc.drop(1))
    }
    MolduraSis(c, titulo, vez) {
        estados.forEachIndexed { i, e ->
            val ic = Fx.chave(e.nome).let { n -> when { "sangr" in n -> IconeSis.vig; "medo" in n || "terror" in n || "maldi" in n -> IconeSis.caveira; "exaust" in n || "cansa" in n || "lent" in n -> IconeSis.agi
                "venen" in n || "toxin" in n -> IconeSis.pocao; else -> IconeSis.aviso } }
            Aparece(i, estados.size, t) {
                Row(Modifier.fillMaxWidth().linhaTracejada(c).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconeRaridade(ic, SisMal, c, 40.dp)
                    Column(Modifier.padding(start = 12.dp).weight(1f)) {
                        Text(e.nome, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = c.ink)
                        if (e.desc.isNotEmpty()) Text(e.desc, fontFamily = FonteUi, fontSize = 14.sp, color = c.mut)
                    }
                    if (e.tempo.isNotEmpty()) Text(e.tempo, fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFFF8A96))
                }
            }
        }
        notas.forEach { Text(it, fontFamily = FonteUi, fontSize = 15.sp, color = c.mut, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) }
    }
}

@Composable
private fun JanConquista(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    MolduraSis(c, null, vez) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconeRaridade(IconeSis.trofeu, c.hi, c, 52.dp)
            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                Text(titulo.uppercase(), fontFamily = FonteUi, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 3.sp, color = c.mut)
                Text(campos.firstOrNull().orEmpty(), fontFamily = FonteNome, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 22.sp, color = Color.White)
            }
            if (campos.size > 1) ChipsSis(listOf(campos[1]), c)
        }
        campos.drop(2).forEach { Text(it, fontFamily = FonteUi, fontSize = 14.sp, color = c.mut, modifier = Modifier.padding(top = 8.dp)) }
    }
}

/** Constelação / patrocínio: olho com anéis, quem fala, a fala e o que deu. */
@Composable
private fun JanMensagem(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val giro = giroSis()
    val patrocinio = "PATROC" in titulo.uppercase()
    MolduraSis(c, titulo, vez) {
        Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
            AneisSis(c, Modifier.size(96.dp), giro)
            Icon(IconeSis.men, null, tint = Color.White, modifier = Modifier.size(36.dp))
        }
        if (campos.size == 1) Text(destaque(campos[0], c.hi), fontFamily = FonteUi, fontWeight = FontWeight.Medium, fontSize = 17.sp, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        else if (campos.size > 1) {
            val quem = campos[0]
            Text(buildAnnotatedString {
                if (patrocinio) { withStyle(SpanStyle(color = c.hi, fontWeight = FontWeight.Bold)) { append(quem) }; append(" patrocinou você.") }
                else { append("A constelação "); withStyle(SpanStyle(color = c.hi, fontWeight = FontWeight.Bold)) { append(quem) }; append(" está observando você.") }
            }, fontFamily = FonteUi, fontWeight = FontWeight.Medium, fontSize = 17.sp, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            val falas = campos.drop(1).filter { it.length > 22 || it.first() in "\"“'" }
            val chips = campos.drop(1).filter { it !in falas }
            falas.forEach { f -> CaixaSis("“" + f.trim('"', '“', '”', '\'') + "”", c, centro = true, serifa = true) }
            if (chips.isNotEmpty()) { Spacer(Modifier.height(12.dp)); ChipsSis(chips, c, centro = true) }
        }
    }
}

@Composable
private fun JanPortal(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val (corpo, botoes) = botoesNoFim(campos, 1)
    val nome = corpo.firstOrNull()?.takeIf { lerLinhaRpg(it) is LinhaRpg.Txt && it.length <= 40 && RX_ATRIB.find(it) == null && !Regex("^rank\\s", RegexOption.IGNORE_CASE).containsMatchIn(it) }
    val pares = ArrayList<LinhaRpg.Par>(); val avisos = ArrayList<String>()
    (if (nome != null) corpo.drop(1) else corpo).forEach { s ->
        when (val l = lerLinhaRpg(s)) { is LinhaRpg.Par -> pares.add(l); is LinhaRpg.Barra -> pares.add(LinhaRpg.Par(l.rot, "${fmtSis(l.v)}/${fmtSis(l.max)}")); else -> avisos.add(s) }
    }
    val giro = giroSis(9000)
    val pulso = if (brilhoSistemaLigado()) rememberInfiniteTransition(label = "core").animateFloat(1f, 1.08f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "core").value else 1f
    MolduraSis(c, titulo, vez) {
        Box(Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.Center) {
            AneisSis(c, Modifier.size(190.dp).graphicsLayer { scaleY = 0.5f }, giro)
            AneisSis(c, Modifier.size(140.dp).graphicsLayer { scaleY = 0.5f }, -giro * 0.6f)
            Box(Modifier.size(120.dp, 56.dp).graphicsLayer { scaleX = pulso; scaleY = pulso }.clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                .background(Brush.radialGradient(listOf(Color.White, c.hi, lerp(c.bg, c.ac, 0.5f), c.bg))))
        }
        if (nome != null) NomeSis(nome, c, 22, centro = true)
        if (pares.isNotEmpty()) { Spacer(Modifier.height(8.dp)); Grade(pares, 2) { p, m -> InfoSis(p.rot, p.valor, c, m, corValor = if ("nivel" in Fx.chave(p.rot)) Color(0xFFFF8A96) else corRaridade(p.valor) ?: c.ink) } }
        avisos.forEach { if (it.length > 40 || Fx.chave(it).let { a -> "abaixo" in a || "perigo" in a || "cuidado" in a || "!" in a }) PerigoSis(it) else LinhaGenerica(it, c, 1f, false) }
        BotoesSis(botoes, c)
    }
}

@Composable
private fun JanDecisao(titulo: String, campos: List<String>, c: CoresSis, vez: Int) {
    val pergunta = campos.firstOrNull()?.takeIf { it.length > 16 || campos.size > 3 }
    val botoes = if (pergunta != null) campos.drop(1) else campos
    MolduraSis(c, titulo, vez) {
        pergunta?.let { Text(destaque(it, c.hi), fontFamily = FonteUi, fontWeight = FontWeight.Medium, fontSize = 17.sp, color = c.ink, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) }
        BotoesSis(botoes.take(3), c)
    }
}

// ───────── ajuste no painel de leitura ─────────

/** Cor e brilho das janelas de sistema (painel "Leitura"). */
@Composable
fun AjusteJanelasSistema() {
    val app = remember { runCatching { com.huryel.novely.NovelyApp.instancia }.getOrNull() } ?: return
    val p = LocalPaleta.current
    val cor by app.prefs.corSistema.estado.collectAsState()
    val brilho by app.prefs.brilhoSistema.estado.collectAsState()
    Text("JANELAS DE SISTEMA", style = androidx.compose.material3.MaterialTheme.typography.labelSmall, color = p.textoSuave, modifier = Modifier.padding(top = 8.dp))
    Row(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PALETA_SISTEMA.forEach { (nome, cc) ->
            val on = corDeNome(cor) == cc
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { app.prefs.corSistema.definir(nome.lowercase()) }.padding(4.dp)) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(cc).border(if (on) 3.dp else 0.dp, Color.White, CircleShape))
                Text(nome, fontSize = 10.sp, color = if (on) p.texto else p.textoSuave)
            }
        }
    }
    LinhaInterruptor("Brilho animado nas janelas de sistema", brilho) { app.prefs.brilhoSistema.definir(it) }
}

