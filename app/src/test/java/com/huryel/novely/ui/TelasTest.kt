package com.huryel.novely.ui

import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.github.takahirom.roborazzi.captureRoboImage
import com.huryel.novely.data.Biblia
import com.huryel.novely.data.Ficha
import com.huryel.novely.data.TipoFicha
import com.huryel.novely.ui.theme.NovelyTheme
import com.huryel.novely.ui.theme.TemaLeitura
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper

// Fotografa telas com dados de exemplo (PNG em build/telas) para conferir o visual sem celular.
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = android.app.Application::class, qualifiers = "w400dp-h860dp-xxhdpi")
class TelasTest {
    private fun foto(nome: String, conteudo: @androidx.compose.runtime.Composable () -> Unit) {
        val act = Robolectric.buildActivity(ComponentActivity::class.java).setup().get()
        act.setContent { NovelyTheme(TemaLeitura.OLED) { androidx.compose.material3.Surface { conteudo() } } }
        repeat(5) { ShadowLooper.idleMainLooper(); Thread.sleep(30) }
        java.io.File("build/telas").mkdirs()
        act.window.decorView.captureRoboImage("build/telas/$nome.png")
    }

    private val exemplo by lazy {
        val fichas = listOf(
            Ficha(1, 1, nome = "Han Seo-jun", apelidos = "Seo-jun", idade = "17", aparencia = "olhos castanhos"),
            Ficha(2, 1, nome = "Kang Min-ho"), Ficha(3, 1, nome = "Baek Do-hyun"), Ficha(4, 1, nome = "Lee Hana"),
            Ficha(5, 1, nome = "Choi Yuna"), Ficha(6, 1, nome = "Ginásio Lee", tipo = TipoFicha.LUGAR),
        )
        val c = listOf(
            "Seo-jun tinha dezessete anos. Os olhos castanhos de Seo-jun fitavam o chão.\n\n— Levanta — disse Kang Min-ho.\n\nSeo-jun treinou no Ginásio Lee com Kang Min-ho, o mestre amigo que ajudou.\n\n* * *\n\nBaek Do-hyun socou Seo-jun, o rival. Baek Do-hyun golpeou de novo.\n\n* * *\n\nLee Hana abraçou Seo-jun. Lee Hana corou.",
            "Seo-jun estava com o braço quebrado. Seo-jun socou a parede.\n\nOs olhos verdes de Seo-jun brilhavam.\n\n* * *\n\nLee Hana beijou Seo-jun.\n\n* * *\n\nChoi Yuna, irmã de Lee Hana, chegou. Choi Yuna e Lee Hana, família.\n\n* * *\n\nBaek Do-hyun morreu na queda.",
            "— Voltei — disse Baek Do-hyun.\n\nKang Min-ho treinou Seo-jun, amigo. Seo-jun agradeceu.\n\n* * *\n\nChoi Yuna ajudou Seo-jun. Choi Yuna e Seo-jun treinaram juntos.\n\n* * *\n\nChoi Yuna e Lee Hana, irmã e família, voltaram para casa.",
        ).mapIndexed { i, t -> Biblia.Cap(i + 1L, "Capítulo ${i + 1}", t) }
        Biblia.analisar(c, fichas)
    }

    @Test fun bibliaViva() {
        for (aba in listOf("ALERTAS", "PESSOAS", "MAPA", "RELACOES")) foto("biblia_$aba") { ConteudoBiblia(exemplo, aba, {}, {}, { _, _ -> }) }
    }

    @Test fun leitores() {
        val L = com.huryel.novely.data.Publicador::Leitura
        val leituras = ArrayList<com.huryel.novely.data.Publicador.Leitura>()
        val r = java.util.Random(7)
        for (u in 1..40) {
            var cap = 1
            while (cap <= 6) {
                val total = 60
                val larga = r.nextInt(100) < (if (cap == 3) 45 else 12)
                val bloco = if (larga) (if (cap == 3) 34 + r.nextInt(3) else r.nextInt(total)) else total - 1
                leituras.add(L("u$u", "c$cap", bloco, total, 300L + r.nextInt(600), 1L, System.currentTimeMillis() - r.nextInt(14) * 86_400_000L, if (u % 4 == 0) "pc" else "android"))
                if (larga) break
                cap++
            }
        }
        val pars = (0 until 60).map { "Parágrafo $it: Seo-jun olhou a chuva bater na janela do ginásio e pensou no que o pai tinha dito." }
        val caps = (1..6).map { Triple("c$it", listOf("O Chão", "Primeiro Soco", "A Conversa Longa", "Sangue", "Final do Torneio", "Depois")[it - 1], pars) }
        val n = calcularNumeros(caps, leituras, mapOf("c1" to (12L to 4L)))
        org.junit.Assert.assertEquals(40, n.leitores)
        org.junit.Assert.assertTrue(n.caps[2].paradaBloco in 34..36)
        foto("leitores") { ConteudoEstatisticas(n, abertoInicial = 2) }
    }

    // ───── efeitos (estado final) ─────
    private val estiloFx = androidx.compose.ui.text.TextStyle(fontSize = androidx.compose.ui.unit.TextUnit(18f, androidx.compose.ui.unit.TextUnitType.Sp), color = androidx.compose.ui.graphics.Color(0xFFEFE8FF))

    private fun fotoModelos(nome: String, ms: List<com.huryel.novely.data.FxModelos.Modelo>) = foto(nome) {
        androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) {
            androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.fillMaxSizeCompat().padding12(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(androidx.compose.ui.unit.Dp(10f))) {
                ms.forEach { m ->
                    androidx.compose.material3.Text(m.nome, color = androidx.compose.ui.graphics.Color(0xFF8D82A8))
                    usoDoModelo(m.texto)?.let { FxBloco(it, estiloFx) }
                }
            }
        }
    }

    @Test fun efeitosModelos() {
        val todos = com.huryel.novely.data.FxModelos.TODOS
        todos.filter { it.grupo == "Janelas de sistema" }.chunked(2).forEachIndexed { i, ms -> fotoModelos("fx_sis_${i + 1}", ms) }
        todos.filter { it.grupo != "Janelas de sistema" }.groupBy { it.grupo }.values.forEachIndexed { i, ms -> fotoModelos("fx_grupo_${i + 1}", ms.take(5)) }
    }

    @Test fun efeitosNoLeitor() {
        val t = listOf(
            "O chat da transmissão era um caos.",
            "[live | 327401] visualizações simultâneas",
            "[chat | fãs: OBRIGADO AKA!!! / AMO VOCÊ! / MEU HERÓI!] ele pegou o celular para uma selfie.",
            "【Sistema】 Você subiu de nível!",
            "[Sistema: Missão aceita]",
            "[Status]\nNome: Aka\nNível: 41\nHP 80/100",
            "— {sussurro: fica quieto} — disse ela.",
            "{telepatia: calma todos eles…}",
        ).joinToString("\n\n")
        val b = montarBlocos(t)
        val efeitos = b.count { it is Bloco.Efeito }
        org.junit.Assert.assertEquals(b.joinToString { it::class.simpleName + ":" + it.plano.take(20) }, 6, efeitos)
        foto("fx_leitor") {
            androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) {
                androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.fillMaxSizeCompat().padding12(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(androidx.compose.ui.unit.Dp(10f))) {
                    b.forEach { bl -> if (bl is Bloco.Efeito) FxBloco(bl.uso, estiloFx) else androidx.compose.material3.Text(bl.plano, style = estiloFx) }
                }
            }
        }
    }

    /** Os três erros vistos no celular (2026-12-01): quadros em pé, janela gigante e frase fora da tela. */
    @Test fun correcoesDoAparelho() {
        val t = listOf(
            "[plano | Escola: todo mundo aprende a ler a tábua | Regras escritas: parar e contar em cada andar | Grupos de doze: com intendente, curandeira, batedor | Ferraria própria: armadura de casca, seda]",
            "[missão | Rank: E · Recompensa: 3 moedas de prata · A guilda compra as carcaças · Contato: Orla]",
            "{zoom: Um corte em forma de V. Na orelha esquerda.}",
        ).joinToString("\n\n")
        val b = montarBlocos(t)
        org.junit.Assert.assertEquals(3, b.count { it is Bloco.Efeito })
        foto("fx_correcoes") {
            androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) {
                androidx.compose.foundation.layout.Column(androidx.compose.ui.Modifier.fillMaxSizeCompat().padding12(), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(androidx.compose.ui.unit.Dp(10f))) {
                    b.forEach { bl -> if (bl is Bloco.Efeito) FxBloco(bl.uso, estiloFx) }
                }
            }
        }
    }

    @Test fun formularioDeModelo() {
        val ms = com.huryel.novely.data.FxModelos.TODOS
        foto("fx_formulario_status") { androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) { EditarModelo(ms.first { it.nome == "Janela de status" }, TemaLeitura.OLED.paleta, estiloFx, {}, {}) } }
        foto("fx_formulario_missao") { androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) { EditarModelo(ms.first { it.nome == "Missão diária" }, TemaLeitura.OLED.paleta, estiloFx, {}, {}) } }
    }

    @Test fun painelDeModelos() {
        foto("fx_painel_editor") { androidx.compose.runtime.CompositionLocalProvider(LocalFxFinal provides true) { PainelModelos(TemaLeitura.OLED.paleta) {} } }
    }
}

private fun androidx.compose.ui.Modifier.fillMaxSizeCompat() = this.fillMaxSize().background(androidx.compose.ui.graphics.Color.Black)
private fun androidx.compose.ui.Modifier.padding12() = this.padding(androidx.compose.ui.unit.Dp(12f))
