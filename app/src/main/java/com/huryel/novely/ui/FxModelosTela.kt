package com.huryel.novely.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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

@Composable
private fun EditarModelo(m: FxModelos.Modelo, p: Paleta, estilo: TextStyle, voltar: () -> Unit, aoInserir: (String) -> Unit) {
    var texto by remember(m) { mutableStateOf(m.texto) }
    val uso = remember(texto) { usoDoModelo(texto) }
    Column(Modifier.fillMaxWidth().fillMaxHeight(0.92f).padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("‹ Modelos", fontSize = 14.sp, color = p.destaque, modifier = Modifier.clickable(onClick = voltar).padding(vertical = 8.dp, horizontal = 4.dp))
            Spacer(Modifier.weight(1f))
            Text(m.nome, fontFamily = p.fonteTitulo, fontSize = 20.sp, color = p.texto)
        }
        Box(Modifier.padding(vertical = 10.dp).fillMaxWidth().heightIn(min = 120.dp).clip(RoundedCornerShape(12.dp)).background(Color.Black).padding(vertical = 8.dp),
            contentAlignment = Alignment.Center) {
            if (uso != null) key(texto) { FxBloco(uso, estilo) }
            else Text("Assim o leitor não reconhece o efeito.\nConfira o nome e separe os campos com |", fontSize = 13.sp, color = Color(0xFFFF8F9F),
                modifier = Modifier.padding(16.dp))
        }
        OutlinedTextField(texto, { texto = it }, minLines = 3, maxLines = 8, label = { Text("Edite os campos") },
            textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 14.sp, color = p.texto),
            modifier = Modifier.fillMaxWidth(), colors = camposCores(p))
        Text("Cada campo vai entre barras |. Linhas como “HP 80/100”, “[x] tarefa”, “Rótulo: valor” e “1. Nome” viram barra, caixa marcada, par e pódio nas janelas de RPG.",
            fontSize = 12.sp, color = p.textoSuave, modifier = Modifier.padding(vertical = 8.dp))
        Spacer(Modifier.weight(1f))
        Text("Inserir no texto", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = p.sobreDestaque,
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(26.dp)).background(if (uso != null) p.destaque else p.borda)
                .clickable(enabled = uso != null) { aoInserir(texto.trim()) }.padding(vertical = 14.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun camposCores(p: Paleta) = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = p.destaque, unfocusedBorderColor = p.borda, focusedTextColor = p.texto, unfocusedTextColor = p.texto, cursorColor = p.destaque,
    focusedLabelColor = p.destaque, unfocusedLabelColor = p.textoSuave, focusedPlaceholderColor = p.textoSuave, unfocusedPlaceholderColor = p.textoSuave,
)
