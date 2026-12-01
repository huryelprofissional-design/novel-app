package com.huryel.novely.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class FxTest {
    @Test fun blocoComCampos() {
        val u = Fx.lerLinha("[Sistema | Missão aceita.]")!!
        assertEquals(FxTipo.SISTEMA, u.def.tipo)
        assertEquals(listOf("Missão aceita."), u.campos)
    }

    @Test fun nomeComAcentoEEspaco() {
        assertEquals(FxTipo.PULSO, Fx.lerLinha("[pulso parado | ele parou]")!!.def.tipo)
        assertEquals(FxTipo.SISTEMA, Fx.lerLinha("[missão | Sobreviva | 500 XP]")!!.def.tipo)
    }

    @Test fun linhaInteiraComFala() {
        val u = Fx.lerLinha("— {sussurro: fica quieto}.")!!
        assertEquals("— fica quieto.", u.campos.single())
    }

    @Test fun cena() {
        val u = Fx.lerLinha("::som chuva")!!
        assertEquals("som", u.nome); assertEquals(listOf("chuva"), u.campos)
    }

    @Test fun textoComumNaoViraEfeito() {
        assertNull(Fx.lerLinha("[nota do autor]"))
        assertNull(Fx.lerLinha("Ele disse {algo} estranho."))
        assertNull(Fx.lerLinha("— Vem — disse Kang."))
    }

    @Test fun limpezaNaoApagaEfeitosNovos() {
        val t = "{sussurro: fica}\n[vida | 100 | 20]\n::vibra\nEle {cora: corou} e saiu."
        assertEquals(t, Limpeza.limparTexto(t))
        assertNotNull(Fx.lerLinha(Limpeza.limparTexto("[chat | Ana: oi | eu: oi]")))
    }

    @Test fun textoSimples() {
        assertEquals("Ele corou e saiu.", Fx.textoSimples("Ele {cora: corou} e saiu."))
        assertEquals("SISTEMA. Missão aceita.", Fx.textoSimples("[sistema | Missão aceita.]"))
    }

    @Test fun efeitoNoMeioDaLinha() {
        val ps = Fx.dividirLinha("[live | 327401] visualizações simultâneas")
        assertEquals(1, ps.size)
        assertEquals(listOf("327401", "visualizações simultâneas"), (ps[0] as FxUso).campos)
        val ch = Fx.dividirLinha("[chat | fãs: OBRIGADO AKA!!! / AMO VOCÊ! / MEU HERÓI!] ele pegou o celular.")
        assertEquals(2, ch.size)
        assertEquals(listOf("fãs: OBRIGADO AKA!!!", "AMO VOCÊ!", "MEU HERÓI!"), (ch[0] as FxUso).campos)
        assertEquals("ele pegou o celular.", ch[1])
        assertEquals(listOf("Ele leu [nota do autor] e riu."), Fx.dividirLinha("Ele leu [nota do autor] e riu."))
    }

    @Test fun jeitosQueAIaEscreve() {
        // 【Sistema】 texto, [Sistema: texto], **[x]**
        assertEquals(listOf("Você subiu de nível!"), (Fx.dividirLinha("【Sistema】 Você subiu de nível!").single() as FxUso).campos)
        assertEquals(listOf("Missão aceita"), Fx.lerLinha("[Sistema: Missão aceita]")!!.campos)
        assertEquals(FxTipo.SISTEMA, Fx.lerLinha("**[ALERTA | Veneno]**")!!.def.tipo)
        assertEquals(FxTipo.SISTEMA, Fx.lerLinha("[Notificação | Nova mensagem]")!!.def.tipo)
    }

    @Test fun janelaEmVariasLinhas() {
        val t = "Ele abriu os olhos.\n\n[Sistema]\nMissão aceita.\nRecompensa: 500 XP\n\nEle sorriu."
        val j = Fx.juntarBlocos(t)
        assertEquals(t.lines().size, j.lines().size)
        val u = j.lines().firstNotNullOf { Fx.lerLinha(it) }
        assertEquals(listOf("Missão aceita.", "Recompensa: 500 XP"), u.campos)
        val aberta = Fx.juntarBlocos("[status | Kang\nHP 80/100\nFOR 40]")
        assertEquals(listOf("Kang", "HP 80/100", "FOR 40"), Fx.lerLinha(aberta.lines().first())!!.campos)
        // texto comum com colchete não vira janela
        assertEquals("[nota]\nEle riu.", Fx.juntarBlocos("[nota]\nEle riu."))
    }

    @Test fun todosOsModelosSaoEntendidos() {
        FxModelos.TODOS.forEach { m ->
            val u = Fx.dividirLinha(Fx.juntarBlocos(m.texto)).firstOrNull { it is FxUso }
            assertNotNull("modelo não reconhecido: ${m.nome} → ${m.texto}", u)
        }
    }

    @Test fun formularioRefazOMesmoTexto() {
        FxModelos.TODOS.forEach { m ->
            val f = com.huryel.novely.ui.lerForma(m.texto) ?: return@forEach
            val t = com.huryel.novely.ui.montarForma(f, f.campos.map { com.huryel.novely.ui.paraCampo(it).texto() })
            assertEquals("formulário mudou o modelo ${m.nome}", Fx.dividirLinha(m.texto).map { (it as? FxUso)?.campos ?: it }, Fx.dividirLinha(t).map { (it as? FxUso)?.campos ?: it })
        }
    }

    @Test fun textoComAsteriscosNaoQuebra() {
        listOf("***", "**", "__", "____", "**[**", "【", "】", "[", "]", "[]", "[ ]").forEach { Fx.dividirLinha(it); Fx.juntarBlocos(it); Fx.lerLinha(it) }
    }
}
