package com.huryel.novely.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.huryel.novely.data.Fx
import com.huryel.novely.data.FxModelos
import com.huryel.novely.data.FxUso
import com.huryel.novely.ui.theme.Paleta

// ───────── Modelos de efeito no editor: escolher, editar os campos com prévia ao vivo e inserir ─────────

/** O efeito que um texto de modelo vira (null = o leitor não vai entender). */
fun usoDoModelo(texto: String): FxUso? =
    Fx.dividirLinha(Fx.juntarBlocos(texto.trim()).lines().firstOrNull { it.isNotBlank() }.orEmpty()).firstOrNull { it is FxUso } as? FxUso

@Composable
fun PainelModelos(p: Paleta, aoInserir: (String) -> Unit) {
    var grupo by rememberSaveable { mutableStateOf(FxModelos.GRUPOS.first()) }
    var busca by rememberSaveable { mutableStateOf("") }
    var editando by remember { mutableStateOf<FxModelos.Modelo?>(null) }
    val estilo = TextStyle(fontFamily = p.fonteLeitura, fontSize = 18.sp, lineHeight = 27.sp, color = p.texto)
    CompositionLocalProvider(LocalFxSilencioso provides true) {
        val m = editando
        if (m != null) EditarModelo(m, p, estilo, { editando = null }, aoInserir)
        else Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f)) {
            Text("Efeitos", fontFamily = p.fonteTitulo, fontSize = 30.sp, color = p.texto, modifier = Modifier.padding(horizontal = 20.dp))
            Text("Toque num modelo para trocar os campos e inserir no texto. Toque na prévia para ver de novo.", fontSize = 12.sp, color = p.textoSuave,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp))
            OutlinedTextField(busca, { busca = it }, singleLine = true, placeholder = { Text("Buscar: status, chefe, chat, sussurro…") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), colors = camposCores(p))
            if (busca.isBlank()) LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(FxModelos.GRUPOS) { gr ->
                    val on = gr == grupo
                    Text(gr, fontSize = 13.sp, color = if (on) p.sobreDestaque else p.texto,
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(if (on) p.destaque else Color.Transparent)
                            .border(1.dp, if (on) p.destaque else p.borda, RoundedCornerShape(16.dp)).clickable { grupo = gr }.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            val q = Fx.chave(busca)
            val lista = remember(grupo, q) {
                if (q.isBlank()) FxModelos.TODOS.filter { it.grupo == grupo }
                else FxModelos.TODOS.filter { Fx.chave(it.nome + " " + it.texto + " " + it.grupo).contains(q) }
            }
            LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(lista, key = { it.grupo + it.nome }) { mo -> CartaoModelo(mo, p, estilo) { editando = mo } }
                if (lista.isEmpty()) item { Text("Nenhum modelo com esse nome.", color = p.textoSuave, modifier = Modifier.padding(8.dp)) }
            }
        }
    }
}

@Composable
private fun CartaoModelo(m: FxModelos.Modelo, p: Paleta, estilo: TextStyle, aoAbrir: () -> Unit) {
    val uso = remember(m.texto) { usoDoModelo(m.texto) }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(p.superficie).border(1.dp, p.borda, RoundedCornerShape(14.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.nome, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = p.texto, modifier = Modifier.weight(1f))
            Text("editar e inserir ›", fontSize = 12.sp, color = p.destaque, modifier = Modifier.clickable(onClick = aoAbrir).padding(4.dp))
        }
        Box(Modifier.padding(vertical = 8.dp).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.Black).padding(vertical = 6.dp)) {
            if (uso != null) FxBloco(uso, estilo)
        }
        Text(m.texto, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = p.textoSuave, maxLines = 3,
            modifier = Modifier.fillMaxWidth().clickable(onClick = aoAbrir))
    }
}

// ───────── P4: formulário por campos ─────────

/** Como o efeito está escrito: [nome | …], {nome: …} (com "— " antes, se for fala) ou ::nome … */
internal data class FormaFx(val tipo: Char, val prefixo: String, val nome: String, val campos: List<String>)

private val RX_FORMA_BLOCO = Regex("^\\[([^\\[\\]|:]{1,30})(?:\\s*\\|\\s*(.*))?\\]$")
private val RX_FORMA_INLINE = Regex("^(—\\s*)?\\{([^{}:]{1,30}):\\s*(.*)\\}$")

internal fun lerForma(t0: String): FormaFx? {
    val t = t0.trim()
    RX_FORMA_BLOCO.find(t)?.let { m -> return FormaFx('b', "", m.groupValues[1].trim(), m.groupValues[2].split('|').map { it.trim() }.filter { it.isNotEmpty() }) }
    RX_FORMA_INLINE.find(t)?.let { m -> return FormaFx('i', m.groupValues[1], m.groupValues[2].trim(), m.groupValues[3].split('|').map { it.trim() }) }
    if (t.startsWith("::")) { val r = t.drop(2).trim(); return FormaFx('c', "", r.substringBefore(' '), r.substringAfter(' ', "").split('|').map { it.trim() }.filter { it.isNotEmpty() }) }
    return null
}

internal fun montarForma(f: FormaFx, cs: List<String>): String {
    val v = cs.map { it.replace("|", "/").trim() }.filter { it.isNotEmpty() }
    return when (f.tipo) {
        'b' -> if (v.isEmpty()) "[${f.nome}]" else "[${f.nome} | ${v.joinToString(" | ")}]"
        'i' -> "${f.prefixo}{${f.nome}: ${v.joinToString(" | ")}}"
        else -> "::${f.nome}" + if (v.isEmpty()) "" else " " + v.joinToString(" | ")
    }
}

/** Um campo do formulário. sep = como rótulo e valor se juntam (": ", " ", ". ", " · "); check = caixa de tarefa. */
internal data class CampoForm(val rot: String?, val sep: String, val valor: String, val check: Boolean = false, val feito: Boolean = false) {
    fun texto(): String = when {
        check -> (if (feito) "[x] " else "[ ] ") + valor
        rot == null -> valor
        else -> rot + sep + valor
    }
}

private val RXF_CHECK = Regex("^\\[( |x|X|✓|✔)?\\]\\s*(.*)$")
private val RXF_BARRA = Regex("^(.{1,30}?)(:\\s*|\\s+)(\\d[\\d.]*\\s*/\\s*\\d[\\d.]*)\\s*$")
private val RXF_POS = Regex("^(\\d{1,2})([.º°)]\\s+)(.+)$")
private val RXF_PAR = Regex("^([^:]{1,26})(:\\s+)(.+)$")
private val RXF_STAT = Regex("^([A-ZÇÃÉÍÓÚ]{2,6})(\\s+)([+−-]?\\d.*)$")

internal fun paraCampo(s: String): CampoForm {
    RXF_CHECK.find(s)?.let { return CampoForm(null, "", it.groupValues[2], check = true, feito = it.groupValues[1].isNotBlank()) }
    RXF_BARRA.find(s)?.let { return CampoForm(it.groupValues[1].trim(), it.groupValues[2], it.groupValues[3]) }
    RXF_POS.find(s)?.let { return CampoForm(it.groupValues[1], it.groupValues[2], it.groupValues[3]) }
    RXF_PAR.find(s)?.let { return CampoForm(it.groupValues[1].trim(), it.groupValues[2], it.groupValues[3]) }
    RXF_STAT.find(s)?.let { return CampoForm(it.groupValues[1], it.groupValues[2], it.groupValues[3]) }
    RX_PALAVRA_NUM.find(s)?.let { return CampoForm(it.groupValues[1], it.groupValues[2], it.groupValues[3]) }
    if (" · " in s) return CampoForm(s.substringBefore(" · ").trim(), " · ", s.substringAfter(" · ").trim())
    return CampoForm(null, "", s)
}

/** Nome do campo simples (sem rótulo próprio), pelo tipo do efeito. */
internal fun dicaCampo(nomeFx: String, i: Int, total: Int): String {
    val d = Fx.def(nomeFx) ?: return "Campo ${i + 1}"
    val nome = "nome" in d.modo.split('+')
    return when (d.tipo) {
        com.huryel.novely.data.FxTipo.PAINEL -> if (nome && i == 0) "Nome" else "Linha"
        com.huryel.novely.data.FxTipo.SISTEMA -> if (i == 0) "Primeira linha (nome ou texto)" else "Linha"
        com.huryel.novely.data.FxTipo.CHEFE -> listOf("Nome do chefe", "Vida antes (%)", "Vida depois (%)").getOrElse(i) { "Fala ou fase" }
        com.huryel.novely.data.FxTipo.BARRA -> (if (total >= 3) listOf("Nome", "De (0 a 100)", "Até (0 a 100)") else listOf("De (0 a 100)", "Até (0 a 100)")).getOrElse(i) { "Campo ${i + 1}" }
        com.huryel.novely.data.FxTipo.CONTAR -> when (d.modo) { "par" -> listOf("De", "Até", "Rótulo"); "desce" -> listOf("Começa em"); "dias" -> listOf("Quantos dias"); else -> listOf("Número", "Rótulo") }.getOrElse(i) { "Campo ${i + 1}" }
        com.huryel.novely.data.FxTipo.CHAT -> if (d.modo == "digitando") listOf("Quem digita", "Mensagem final").getOrElse(i) { "Mensagem" } else "Mensagem (Nome: texto · eu: texto)"
        com.huryel.novely.data.FxTipo.TRADUZ -> listOf("Original", "Tradução").getOrElse(i) { "Campo" }
        com.huryel.novely.data.FxTipo.CORRIGE -> listOf("Palavra riscada", "Palavra nova").getOrElse(i) { "Campo" }
        com.huryel.novely.data.FxTipo.DIVIDE -> "Lado ${i + 1}"
        com.huryel.novely.data.FxTipo.ESCOLHA -> listOf("Opção escolhida", "Opção riscada").getOrElse(i) { "Opção" }
        com.huryel.novely.data.FxTipo.OBITO -> listOf("Nome", "Datas").getOrElse(i) { "Campo" }
        com.huryel.novely.data.FxTipo.ABERTURA -> listOf("Rótulo pequeno", "Título grande").getOrElse(i) { "Campo" }
        com.huryel.novely.data.FxTipo.FICHA -> if (i == 0) "Nome" else "Detalhe"
        com.huryel.novely.data.FxTipo.CONQUISTA -> if (i == 0) "Nome" else "Extra"
        com.huryel.novely.data.FxTipo.LIGACAO -> "Quem liga"
        com.huryel.novely.data.FxTipo.SELO -> "Texto do carimbo"
        com.huryel.novely.data.FxTipo.QUADROS, com.huryel.novely.data.FxTipo.SLOTS -> "Item ${i + 1}"
        com.huryel.novely.data.FxTipo.MULTIDAO -> "Voz ${i + 1}"
        com.huryel.novely.data.FxTipo.TERMINAL, com.huryel.novely.data.FxTipo.LOG, com.huryel.novely.data.FxTipo.CREDITOS -> "Linha ${i + 1}"
        else -> if (total <= 1) "Texto" else "Campo ${i + 1}"
    }
}

private val ACEITA_LINHAS = setOf(com.huryel.novely.data.FxTipo.PAINEL, com.huryel.novely.data.FxTipo.JANELA, com.huryel.novely.data.FxTipo.CHAT,
    com.huryel.novely.data.FxTipo.QUADROS, com.huryel.novely.data.FxTipo.MULTIDAO, com.huryel.novely.data.FxTipo.TERMINAL, com.huryel.novely.data.FxTipo.CREDITOS,
    com.huryel.novely.data.FxTipo.LOG, com.huryel.novely.data.FxTipo.SLOTS, com.huryel.novely.data.FxTipo.FICHA, com.huryel.novely.data.FxTipo.CHEFE, com.huryel.novely.data.FxTipo.SISTEMA)

@Composable
internal fun EditarModelo(m: FxModelos.Modelo, p: Paleta, estilo: TextStyle, voltar: () -> Unit, aoInserir: (String) -> Unit) {
    val forma = remember(m) { lerForma(m.texto) }
    val campos = remember(m) { mutableStateListOf<CampoForm>().apply { forma?.campos?.forEach { add(paraCampo(it)) } } }
    var comoTexto by remember(m) { mutableStateOf(forma == null) }
    var textoLivre by remember(m) { mutableStateOf(m.texto) }
    val texto = if (comoTexto || forma == null) textoLivre else montarForma(forma, campos.map { it.texto() })
    val uso = remember(texto) { usoDoModelo(texto) }
    val def = forma?.let { Fx.def(it.nome) }
    Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹ Modelos", fontSize = 14.sp, color = p.destaque, modifier = Modifier.clickable(onClick = voltar).padding(vertical = 8.dp, horizontal = 4.dp))
            Spacer(Modifier.weight(1f))
            Text(m.nome, fontFamily = p.fonteTitulo, fontSize = 20.sp, color = p.texto)
        }
        Box(Modifier.padding(vertical = 10.dp).fillMaxWidth().heightIn(min = 120.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black).padding(vertical = 8.dp),
            contentAlignment = Alignment.Center) {
            if (uso != null) key(texto) { FxBloco(uso, estilo) }
            else Text("Assim o leitor não reconhece o efeito.\nConfira o nome e os campos.", fontSize = 13.sp, color = Color(0xFFFF8F9F), modifier = Modifier.padding(16.dp))
        }
        if (comoTexto || forma == null) {
            OutlinedTextField(textoLivre, { textoLivre = it }, minLines = 3, maxLines = 8, label = { Text("Texto do efeito") },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = p.texto), modifier = Modifier.fillMaxWidth(), colors = camposCores(p))
            Text("Cada campo vai entre barras |.", fontSize = 12.sp, color = p.textoSuave, modifier = Modifier.padding(vertical = 6.dp))
        } else {
            campos.forEachIndexed { i, c -> CampoLinha(c, if (c.rot == null && !c.check) dicaCampo(forma.nome, i, campos.size) else null, p,
                aoMudar = { campos[i] = it }, aoTirar = { campos.removeAt(i) }) }
            if (def != null && (def.tipo in ACEITA_LINHAS || campos.isEmpty())) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 6.dp)) {
                BotaoMini("+ linha", p) { campos.add(CampoForm(null, "", "")) }
                if (def.tipo == com.huryel.novely.data.FxTipo.PAINEL || def.tipo == com.huryel.novely.data.FxTipo.JANELA || def.tipo == com.huryel.novely.data.FxTipo.SISTEMA) {
                    BotaoMini("+ barra", p) { campos.add(CampoForm("HP", " ", "100/100")) }
                    BotaoMini("+ rótulo", p) { campos.add(CampoForm("Rótulo", ": ", "")) }
                    BotaoMini("+ tarefa", p) { campos.add(CampoForm(null, "", "", check = true)) }
                }
            }
        }
        if (forma != null) Text(if (comoTexto) "Voltar para os campos" else "Editar como texto", fontSize = 13.sp, color = p.destaque,
            modifier = Modifier.clickable {
                if (comoTexto) { lerForma(textoLivre)?.let { f -> campos.clear(); f.campos.forEach { campos.add(paraCampo(it)) } } }
                else textoLivre = texto
                comoTexto = !comoTexto
            }.padding(vertical = 10.dp))
        Text(texto, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = p.textoSuave, modifier = Modifier.padding(bottom = 10.dp))
        Text("Inserir no texto", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.sobreDestaque,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp).clip(RoundedCornerShape(26.dp)).background(if (uso != null) p.destaque else p.borda)
                .clickable(enabled = uso != null) { aoInserir(texto.trim()) }.padding(vertical = 14.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun CampoLinha(c: CampoForm, dica: String?, p: Paleta, aoMudar: (CampoForm) -> Unit, aoTirar: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        if (c.check) androidx.compose.material3.Checkbox(c.feito, { aoMudar(c.copy(feito = it)) },
            colors = androidx.compose.material3.CheckboxDefaults.colors(checkedColor = p.destaque, uncheckedColor = p.textoSuave))
        if (c.rot != null) OutlinedTextField(c.rot, { aoMudar(c.copy(rot = it)) }, singleLine = true, label = { Text("Rótulo") },
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, color = p.texto), modifier = Modifier.weight(0.38f).padding(end = 6.dp), colors = camposCores(p))
        OutlinedTextField(c.valor, { aoMudar(c.copy(valor = it)) }, singleLine = true,
            label = { Text(when { c.check -> "Tarefa"; c.rot != null -> "Valor"; else -> dica ?: "Texto" }) },
            textStyle = TextStyle(fontSize = 14.sp, color = p.texto), modifier = Modifier.weight(if (c.rot != null) 0.62f else 1f), colors = camposCores(p))
        Text("×", fontSize = 20.sp, color = p.textoSuave, modifier = Modifier.clickable(onClick = aoTirar).padding(horizontal = 8.dp, vertical = 6.dp))
    }
}

@Composable
private fun BotaoMini(t: String, p: Paleta, acao: () -> Unit) {
    Text(t, fontSize = 12.sp, color = p.texto, modifier = Modifier.clip(RoundedCornerShape(14.dp)).border(1.dp, p.borda, RoundedCornerShape(14.dp))
        .clickable(onClick = acao).padding(horizontal = 12.dp, vertical = 6.dp))
}

@Composable
private fun camposCores(p: Paleta) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = p.destaque, unfocusedBorderColor = p.borda, focusedTextColor = p.texto, unfocusedTextColor = p.texto, cursorColor = p.destaque,
    focusedLabelColor = p.destaque, unfocusedLabelColor = p.textoSuave, focusedPlaceholderColor = p.textoSuave, unfocusedPlaceholderColor = p.textoSuave,
)
