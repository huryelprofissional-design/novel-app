package com.huryel.novely.data

import java.text.Normalizer

/**
 * Efeitos de escrita (versão 2026-11-18, escolhidos pelo autor na página "Efeitos do zero").
 * Três jeitos de escrever (o nome aceita acento ou não, maiúscula ou não):
 *   {nome: texto}            dentro da frase (vira estilo) ou sozinho na linha (vira efeito animado). "— {sussurro: fica}" também.
 *   [nome | campo | campo]   linha sozinha: janelas, fichas, barras, chat, carimbos…
 *   ::nome resto             linha sozinha: coisa da cena (som, vibração, partículas, pausa…)
 * A tabela completa está em cofre/50-Recursos/Efeitos.md e no Maestro.
 */
enum class FxTipo {
    LETRAS, FRASE, DIGITAR, DECIFRAR, TRADUZ, CORRIGE, ECO, MULTIDAO, JANELA, FICHA, CONTAR, BARRA, CHAT, NOTIF, CARTA,
    SELO, CONQUISTA, QUADROS, DIVIDE, ESCOLHA, PULSO, LIGACAO, TERMINAL, OBITO, LEGENDA, ABERTURA, CREDITOS, CORTE, RACHA,
    GOTAS, RELOGIO, PARTICULAS, TINTA, VINHETA, RESPIRO, ONDAS, PAUSA,
    /** janelas de RPG com linhas que se entendem sozinhas (barras "HP 80/100", "[x] tarefa", "Rótulo: valor", "1. Nome") */
    PAINEL, CHEFE, LOG, SLOTS,
    /** janelas de sistema no design do autor (ui/FxSistema.kt); modo = tipo da janela */
    SISTEMA,
}

/** modo = variação dentro do tipo; rotulo = título fixo (janela, barra, contador…); padrao = texto quando o autor não escreve nada. */
data class FxDef(val tipo: FxTipo, val modo: String = "", val rotulo: String = "", val padrao: String = "")

/** Um efeito encontrado numa linha. */
data class FxUso(val nome: String, val def: FxDef, val campos: List<String>)

object Fx {
    fun chave(s: String): String = Normalizer.normalize(s.trim().lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").replace(Regex("\\s+"), " ")

    private fun l(m: String) = FxDef(FxTipo.LETRAS, m)
    private fun f(m: String) = FxDef(FxTipo.FRASE, m)
    private fun p(m: String) = FxDef(FxTipo.PARTICULAS, m)

    val CATALOGO: Map<String, FxDef> = linkedMapOf(
        // voz e fala
        "sussurro" to f("sussurro"), "treme" to l("tremer"), "eco" to FxDef(FxTipo.ECO), "duas" to f("duplo"),
        "multidao" to FxDef(FxTipo.MULTIDAO), "traduz" to FxDef(FxTipo.TRADUZ), "bebado" to f("balancar"),
        "gagueja" to FxDef(FxTipo.DIGITAR), "canta" to p("notas"), "comando" to l("dourar"), "crianca" to l("pulo"),
        // mente
        "flutua" to l("subir"), "intrusa" to f("intrusa"), "telepatia" to f("aura"), "memoria" to f("sepia"),
        "corrige" to FxDef(FxTipo.CORRIGE), "conta" to FxDef(FxTipo.DIGITAR), "plano" to FxDef(FxTipo.QUADROS),
        "panico" to f("panico"), "divide" to FxDef(FxTipo.DIVIDE), "escolha" to FxDef(FxTipo.ESCOLHA),
        "lida" to FxDef(FxTipo.DECIFRAR), "loucura" to l("espalhar"), "ideia" to f("flash"), "tontura" to f("duplo"),
        // sistema
        "sistema" to FxDef(FxTipo.JANELA, "azul", "SISTEMA"), "status" to FxDef(FxTipo.FICHA),
        "nivel" to FxDef(FxTipo.CONTAR, "par", "nível"), "alerta" to FxDef(FxTipo.JANELA, "vermelho", "PERIGO"),
        "missao" to FxDef(FxTipo.JANELA, "azul", "MISSÃO"), "habilidade" to FxDef(FxTipo.CONQUISTA, rotulo = "Habilidade nova"),
        "vida" to FxDef(FxTipo.BARRA, "vermelho", "VIDA"), "tempo" to FxDef(FxTipo.CONTAR, "desce", "segundos"),
        "rank" to FxDef(FxTipo.SELO, "ouro", "RANK "), "loja" to FxDef(FxTipo.JANELA, "ouro", "LOJA"),
        "defeito" to FxDef(FxTipo.DECIFRAR), "constelacao" to FxDef(FxTipo.JANELA, "roxo", "CONSTELAÇÃO"),
        "inventario" to FxDef(FxTipo.SLOTS), "recompensa" to p("moedas"),
        "penalidade" to FxDef(FxTipo.JANELA, "vermelho", "PENALIDADE"), "xp" to FxDef(FxTipo.CONTAR, "sobe", "XP"),
        "mana" to FxDef(FxTipo.BARRA, "azul", "MANA"), "titulo" to FxDef(FxTipo.SELO, "roxo"),
        // luta
        "corte" to FxDef(FxTipo.CORTE), "tecnica" to l("zoom"), "quebra" to FxDef(FxTipo.RACHA),
        "desmaio" to FxDef(FxTipo.VINHETA, "preto"), "final" to l("zoom"), "dano" to FxDef(FxTipo.CONTAR, "sobe", "de dano"),
        "pressao" to f("esmaga"),
        // magia
        "feitico" to p("faiscas"), "runa" to l("dourar"), "portal" to FxDef(FxTipo.TINTA, "roxo"), "cura" to p("vagalumes"),
        "maldicao" to FxDef(FxTipo.TINTA, "vinho"), "invoca" to f("crescer"), "teleporte" to l("juntar"),
        "barreira" to f("aura"), "gelo" to l("congelar"), "fogo" to p("brasas"), "profecia" to FxDef(FxTipo.DIGITAR, "italico"),
        "pacto" to FxDef(FxTipo.GOTAS),
        // murim
        "qi" to f("aura"), "reino" to FxDef(FxTipo.CONQUISTA, rotulo = "Avanço de reino"), "pulso" to FxDef(FxTipo.PULSO),
        "pilula" to p("brilhos"), "desafio" to FxDef(FxTipo.SELO, "vermelho", padrao = "DESAFIO"),
        "pulso parado" to FxDef(FxTipo.PULSO, "plano"), "arrogante" to f("grito"), "aura" to f("esmaga"),
        // ficção científica
        "hud" to FxDef(FxTipo.JANELA, "verde", "HUD"), "holo" to f("holo"), "terminal" to FxDef(FxTipo.TERMINAL),
        "invasao" to FxDef(FxTipo.TERMINAL), "ia" to FxDef(FxTipo.DIGITAR), "implante" to FxDef(FxTipo.DECIFRAR),
        "salto" to p("estrelas"), "alarme" to f("alarme"), "download" to FxDef(FxTipo.BARRA, "azul", "DOWNLOAD"),
        "scan" to f("scan"), "neon" to l("neon"), "clone" to f("duplo"),
        // terror e sobrenatural
        "parede" to l("sangrar"), "sussurros" to FxDef(FxTipo.MULTIDAO), "derrete" to l("derreter"),
        "impronunciavel" to FxDef(FxTipo.DECIFRAR), "observa" to f("respirar"), "relogio" to FxDef(FxTipo.RELOGIO),
        // romance e cena quente
        "coracao" to f("coracao"), "cora" to f("corar"), "olhar" to f("lento"), "perto" to l("juntar"), "maos" to f("respirar"),
        "confessa" to FxDef(FxTipo.DIGITAR), "ciume" to f("furia"), "promessa" to l("dourar"), "carta" to FxDef(FxTipo.CARTA),
        "danca" to f("balancar"), "chat" to FxDef(FxTipo.CHAT), "ofegante" to FxDef(FxTipo.RESPIRO), "quente" to f("quente"),
        // sangue
        "escorre" to FxDef(FxTipo.GOTAS), "dor" to l("sangrar"), "mortos" to FxDef(FxTipo.CONTAR, "sobe", "mortos"),
        "furia" to f("furia"), "turvo" to f("desmaio"), "ferida" to FxDef(FxTipo.FICHA, "vermelho"), "lamina" to FxDef(FxTipo.CORTE),
        "sujo" to l("sangrar"), "morte" to FxDef(FxTipo.OBITO),
        // comédia
        "grilos" to FxDef(FxTipo.DIGITAR, padrao = "cri…  cri…  cri…"), "raiva" to f("raiva"), "alma" to l("fantasma"),
        "zoom" to f("zoom"), "mentira" to FxDef(FxTipo.SELO, "vermelho", padrao = "MENTIRA"),
        "plateia" to FxDef(FxTipo.MULTIDAO, padrao = "kkkk|hahaha|kkk|haha|kkkkk"),
        // clima, tempo, mistério, letra
        "aurora" to f("aurora"), "depois" to FxDef(FxTipo.LEGENDA), "lugar" to FxDef(FxTipo.LEGENDA),
        "regressao" to FxDef(FxTipo.RELOGIO), "dias" to FxDef(FxTipo.CONTAR, "dias", "dias"), "documento" to FxDef(FxTipo.CARTA),
        "revela" to l("zoom"), "trancado" to FxDef(FxTipo.SELO, "roxo", padrao = "???"), "assina" to FxDef(FxTipo.DIGITAR, "italico"),
        "senha" to FxDef(FxTipo.DECIFRAR), "pausa" to FxDef(FxTipo.PAUSA), "cores" to l("arco"),
        // telas
        "ligacao" to FxDef(FxTipo.LIGACAO), "chamada" to FxDef(FxTipo.LIGACAO), "noticia" to FxDef(FxTipo.NOTIF, rotulo = "Jornal"),
        "rede" to FxDef(FxTipo.NOTIF, rotulo = "Rede social"), "live" to FxDef(FxTipo.CONTAR, "sobe", "assistindo"),
        "apagada" to FxDef(FxTipo.CHAT, "apagada"), "visto" to FxDef(FxTipo.CHAT, "visto"), "banco" to FxDef(FxTipo.NOTIF, rotulo = "Banco"),
        "e-mail" to FxDef(FxTipo.NOTIF, rotulo = "E-mail"), "email" to FxDef(FxTipo.NOTIF, rotulo = "E-mail"),
        "digitando" to FxDef(FxTipo.CHAT, "digitando"), "bateria" to FxDef(FxTipo.BARRA, "vermelho", "BATERIA"),
        // som e celular
        "vibra" to FxDef(FxTipo.ONDAS, "vibra", padrao = "bzz"), "som" to FxDef(FxTipo.ONDAS, "som"), "trilha" to FxDef(FxTipo.ONDAS, "som"),
        "batida" to f("batida"), "flash" to f("flash"), "sino" to FxDef(FxTipo.ONDAS, "sino", padrao = "dong…"),
        // começos e personagens
        "abertura" to FxDef(FxTipo.ABERTURA), "creditos" to FxDef(FxTipo.CREDITOS), "epigrafe" to f("epigrafe"),
        "entra" to FxDef(FxTipo.ABERTURA), "ficha" to FxDef(FxTipo.FICHA), "afinidade" to FxDef(FxTipo.BARRA, "rosa", "AFINIDADE"),
        // RPG e sistema (modelos de 2026-11-29)
        "atributos" to FxDef(FxTipo.PAINEL, "azul+nome", "STATUS"), "janela de status" to FxDef(FxTipo.PAINEL, "azul+nome", "STATUS"),
        "missao diaria" to FxDef(FxTipo.PAINEL, "azul", "MISSÃO DIÁRIA"), "quest diaria" to FxDef(FxTipo.PAINEL, "azul", "MISSÃO DIÁRIA"),
        "item" to FxDef(FxTipo.PAINEL, "raridade+nome", "ITEM OBTIDO"), "skill" to FxDef(FxTipo.PAINEL, "roxo+nome", "HABILIDADE"),
        "subiu" to FxDef(FxTipo.PAINEL, "ouro", "SUBIU DE NÍVEL"), "level up" to FxDef(FxTipo.PAINEL, "ouro", "SUBIU DE NÍVEL"),
        "dungeon" to FxDef(FxTipo.PAINEL, "vermelho+nome", "PORTAL"), "masmorra" to FxDef(FxTipo.PAINEL, "vermelho+nome", "PORTAL"),
        "chefe" to FxDef(FxTipo.CHEFE), "boss" to FxDef(FxTipo.CHEFE), "classe" to FxDef(FxTipo.PAINEL, "roxo+nome", "CLASSE NOVA"),
        "conquista" to FxDef(FxTipo.CONQUISTA, rotulo = "Conquista"), "registro" to FxDef(FxTipo.LOG), "log" to FxDef(FxTipo.LOG),
        "grupo" to FxDef(FxTipo.PAINEL, "azul", "GRUPO"), "ranking" to FxDef(FxTipo.PAINEL, "ouro", "RANKING"),
        "decisao" to FxDef(FxTipo.PAINEL, "azul+botoes", "ESCOLHA DO SISTEMA"), "patrocinio" to FxDef(FxTipo.PAINEL, "ouro+nome", "PATROCÍNIO"),
        "condicao" to FxDef(FxTipo.PAINEL, "vermelho+nome", "CONDIÇÃO"), "evolucao" to FxDef(FxTipo.PAINEL, "roxo", "EVOLUÇÃO"),
        "mochila" to FxDef(FxTipo.SLOTS), "recompensas" to FxDef(FxTipo.PAINEL, "ouro", "RECOMPENSAS"),
        "tutorial" to FxDef(FxTipo.PAINEL, "verde", "TUTORIAL"), "guilda" to FxDef(FxTipo.PAINEL, "roxo+nome", "GUILDA"),
        "dungeon concluida" to FxDef(FxTipo.PAINEL, "ouro", "DUNGEON CONCLUÍDA"), "morte do jogador" to FxDef(FxTipo.PAINEL, "vermelho", "VOCÊ MORREU"),
        // nomes que a IA costuma usar para as janelas
        "notificacao" to FxDef(FxTipo.JANELA, "azul", "SISTEMA"), "mensagem" to FxDef(FxTipo.JANELA, "azul", "SISTEMA"),
        "janela" to FxDef(FxTipo.JANELA, "azul", "SISTEMA"), "aviso" to FxDef(FxTipo.JANELA, "vermelho", "PERIGO"),
        "quest" to FxDef(FxTipo.JANELA, "azul", "MISSÃO"),
        // Janelas de sistema (design do autor, 2026-12-01): substituem as versões de cima com o mesmo nome
        "sistema" to FxDef(FxTipo.SISTEMA, "janela", "SISTEMA"), "janela" to FxDef(FxTipo.SISTEMA, "janela", "SISTEMA"), "mensagem" to FxDef(FxTipo.SISTEMA, "janela", "SISTEMA"),
        "status" to FxDef(FxTipo.SISTEMA, "status", "STATUS"), "atributos" to FxDef(FxTipo.SISTEMA, "status", "STATUS"), "janela de status" to FxDef(FxTipo.SISTEMA, "status", "STATUS"),
        "alerta" to FxDef(FxTipo.SISTEMA, "alerta", "AVISO"), "aviso" to FxDef(FxTipo.SISTEMA, "alerta", "AVISO"), "penalidade" to FxDef(FxTipo.SISTEMA, "alerta", "PENALIDADE"),
        "morte do jogador" to FxDef(FxTipo.SISTEMA, "alerta", "VOCÊ MORREU"), "missao" to FxDef(FxTipo.SISTEMA, "missao", "MISSÃO"), "quest" to FxDef(FxTipo.SISTEMA, "missao", "MISSÃO"),
        "missao de emergencia" to FxDef(FxTipo.SISTEMA, "missao", "MISSÃO DE EMERGÊNCIA"), "missao diaria" to FxDef(FxTipo.SISTEMA, "missao", "MISSÃO DIÁRIA"), "quest diaria" to FxDef(FxTipo.SISTEMA, "missao", "MISSÃO DIÁRIA"),
        "habilidade" to FxDef(FxTipo.SISTEMA, "skill", "NOVA HABILIDADE"), "skill" to FxDef(FxTipo.SISTEMA, "skill", "NOVA HABILIDADE"), "nova habilidade" to FxDef(FxTipo.SISTEMA, "skill", "NOVA HABILIDADE"),
        "classe" to FxDef(FxTipo.SISTEMA, "skill", "CLASSE NOVA"), "subiu" to FxDef(FxTipo.SISTEMA, "levelup", "LEVEL UP"), "level up" to FxDef(FxTipo.SISTEMA, "levelup", "LEVEL UP"),
        "notificacao" to FxDef(FxTipo.SISTEMA, "toast", ""), "item" to FxDef(FxTipo.SISTEMA, "item", "ITEM OBTIDO"), "titulo" to FxDef(FxTipo.SISTEMA, "titulo", "TÍTULO ADQUIRIDO"),
        "caixa" to FxDef(FxTipo.SISTEMA, "caixa", "CAIXA MISTERIOSA"), "caixa misteriosa" to FxDef(FxTipo.SISTEMA, "caixa", "CAIXA MISTERIOSA"), "caixas" to FxDef(FxTipo.SISTEMA, "caixas", "CAIXAS"),
        "recompensas" to FxDef(FxTipo.SISTEMA, "recompensas", "RECOMPENSAS OBTIDAS"), "escolha de recompensa" to FxDef(FxTipo.SISTEMA, "escolha", "ESCOLHA UMA RECOMPENSA"), "inventario" to FxDef(FxTipo.SISTEMA, "inventario", "INVENTÁRIO"),
        "mochila" to FxDef(FxTipo.SISTEMA, "inventario", "INVENTÁRIO"), "loja" to FxDef(FxTipo.SISTEMA, "loja", "LOJA DO SISTEMA"), "habilidades" to FxDef(FxTipo.SISTEMA, "habilidades", "HABILIDADES"),
        "evolucao" to FxDef(FxTipo.SISTEMA, "evolucao", "EVOLUÇÃO DE CLASSE"), "evolucao de classe" to FxDef(FxTipo.SISTEMA, "evolucao", "EVOLUÇÃO DE CLASSE"), "condicao" to FxDef(FxTipo.SISTEMA, "condicao", "ESTADO ANORMAL"),
        "estado anormal" to FxDef(FxTipo.SISTEMA, "condicao", "ESTADO ANORMAL"), "conquista" to FxDef(FxTipo.SISTEMA, "conquista", "CONQUISTA DESBLOQUEADA"), "reino" to FxDef(FxTipo.SISTEMA, "conquista", "AVANÇO DE REINO"),
        "constelacao" to FxDef(FxTipo.SISTEMA, "mensagem", "MENSAGEM"), "patrocinio" to FxDef(FxTipo.SISTEMA, "mensagem", "PATROCÍNIO"), "dungeon" to FxDef(FxTipo.SISTEMA, "portal", "PORTAL DETECTADO"),
        "masmorra" to FxDef(FxTipo.SISTEMA, "portal", "PORTAL DETECTADO"), "portal detectado" to FxDef(FxTipo.SISTEMA, "portal", "PORTAL DETECTADO"), "decisao" to FxDef(FxTipo.SISTEMA, "decisao", "ESCOLHA DO SISTEMA"),
        "grupo" to FxDef(FxTipo.SISTEMA, "janela", "GRUPO"), "ranking" to FxDef(FxTipo.SISTEMA, "janela", "RANKING"), "tutorial" to FxDef(FxTipo.SISTEMA, "janela", "TUTORIAL"),
        "guilda" to FxDef(FxTipo.SISTEMA, "janela+nome", "GUILDA"), "dungeon concluida" to FxDef(FxTipo.SISTEMA, "janela", "DUNGEON CONCLUÍDA"), "registro" to FxDef(FxTipo.SISTEMA, "janela", "REGISTRO"),
        "log" to FxDef(FxTipo.SISTEMA, "janela", "REGISTRO"), "hud" to FxDef(FxTipo.SISTEMA, "janela", "HUD"),
    )

    fun def(nome: String): FxDef? = CATALOGO[chave(nome)]
    fun conhecido(nome: String) = def(nome) != null

    private val RX_LINHA_INLINE = Regex("^(—\\s*)?\\{([^{}:\\n]{1,30}):\\s*([^{}\\n]*)\\}\\s*([.!?…]*)$")
    /** {nome: texto} dentro da frase. */
    val RX_INLINE = Regex("\\{([^{}:\\n]{1,30}):\\s*([^{}\\n]*)\\}")

    private fun campos(s: String) = s.split('|').map { it.trim() }

    private val RX_BLOCO_MEIO = Regex("\\[([^\\[\\]|:\\n]{1,30})(?:[|:]([^\\[\\]\\n]*))?\\]")

    /** 【Sistema】, ［x］ e **[x]** viram [x]. */
    fun normalizar(l0: String): String {
        var l = l0.replace('【', '[').replace('】', ']').replace('［', '[').replace('］', ']').trim()
        if (l.length >= 5 && ((l.startsWith("**") && l.endsWith("**")) || (l.startsWith("__") && l.endsWith("__")))) {
            val dentro = l.substring(2, l.length - 2).trim()
            if (dentro.startsWith("[") || dentro.startsWith("::")) l = dentro
        }
        return l
    }

    private val RX_SO_NOME = Regex("^\\[([^\\[\\]|:\\n]{1,30})\\]$")
    private val RX_ABERTO = Regex("^\\[([^\\[\\]|:\\n]{1,30})[|:]([^\\]]*)$")

    /**
     * Janelas escritas em várias linhas viram uma linha só (as linhas usadas ficam vazias, para a contagem não mudar):
     *   [Sistema]            ou   [status | Kang
     *   Missão aceita.            HP 80/100]
     *   Recompensa: 500 XP
     */
    fun juntarBlocos(texto: String): String {
        if ('[' !in texto && '【' !in texto && '［' !in texto) return texto
        val ls = texto.lines().toMutableList()
        var i = 0
        while (i < ls.size) {
            val l = normalizar(ls[i])
            val so = RX_SO_NOME.find(l)
            val ab = if (so == null) RX_ABERTO.find(l) else null
            val m = so ?: ab
            val d = m?.let { def(it.groupValues[1]) }
            if (m == null || d == null || (so != null && d.padrao.isNotEmpty())) { i++; continue }
            val cs = ArrayList<String>()
            if (ab != null && ab.groupValues[2].isNotBlank()) cs.add(ab.groupValues[2].trim())
            var j = i + 1
            var fechou = so != null
            while (j < ls.size && ls[j].isNotBlank() && j - i <= 16) {
                var t = ls[j].trim().removePrefix("- ").removePrefix("• ").trim()
                if (so != null && (lerLinha(t) != null || t.startsWith("—") || t.length > 90)) break
                if (!fechou && t.endsWith("]")) { cs.add(t.dropLast(1).trim()); j++; fechou = true; break }
                cs.add(t); j++
            }
            if (!fechou || cs.isEmpty()) { i++; continue }
            ls[i] = "[" + m.groupValues[1].trim() + " | " + cs.filter { it.isNotEmpty() }.joinToString(" | ") + "]"
            for (k in i + 1 until j) ls[k] = ""
            i = j
        }
        return ls.joinToString("\n")
    }
    private val SEPARA_BARRA = setOf(FxTipo.CHAT, FxTipo.QUADROS, FxTipo.MULTIDAO, FxTipo.CREDITOS, FxTipo.TERMINAL, FxTipo.FICHA, FxTipo.SLOTS, FxTipo.LOG)

    /** Efeitos [nome | …] e ::nome também no meio da linha (texto antes e depois vira parágrafo; num contador, o texto curto depois vira rótulo). */
    fun dividirLinha(linha: String): List<Any> {
        lerLinha(linha)?.let { return listOf(it) }
        val saida = ArrayList<Any>()
        var resto = normalizar(linha)
        // "::nome" depois de texto
        while (true) {
            val m = RX_BLOCO_MEIO.findAll(resto).firstOrNull { def(it.groupValues[1]) != null } ?: break
            val antes = resto.substring(0, m.range.first).trim()
            var depois = resto.substring(m.range.last + 1).trim()
            if (antes.isNotEmpty()) saida.add(antes)
            var u = lerLinha(m.value) ?: break
            if (u.def.tipo == FxTipo.CONTAR && depois.isNotEmpty() && depois.length <= 40 && u.campos.size == 1) {
                u = u.copy(campos = u.campos + depois.trimEnd('.')); depois = ""
            }
            // "[Sistema] Você subiu de nível!": o texto depois é o conteúdo da janela
            if (u.campos.isEmpty() && u.def.padrao.isEmpty() && depois.isNotEmpty() && antes.isEmpty()) { u = u.copy(campos = listOf(depois)); depois = "" }
            saida.add(u)
            resto = depois
        }
        if (resto.isNotBlank()) saida.add(resto.trim())
        return if (saida.any { it is FxUso }) saida else listOf(linha)
    }

    /** O efeito de uma linha inteira, ou null se a linha é texto comum. */
    fun lerLinha(linha0: String): FxUso? {
        val l = normalizar(linha0)
        if (l.length < 3) return null
        if (l.startsWith("[") && l.endsWith("]") && !l.startsWith("[[")) {
            val dentro = l.substring(1, l.length - 1)
            // [Sistema: Missão aceita] também vale
            val ps = if ('|' !in dentro && ':' in dentro && def(dentro.substringBefore(':')) != null)
                listOf(dentro.substringBefore(':')) + campos(dentro.substringAfter(':')) else campos(dentro)
            val d = def(ps[0]) ?: return null
            val cs = ps.drop(1).filter { it.isNotEmpty() }
            return FxUso(chave(ps[0]), d, if (d.tipo in SEPARA_BARRA) cs.flatMap { it.split(" / ").map(String::trim) }.filter { it.isNotEmpty() } else cs)
        }
        if (l.startsWith("::")) {
            val r = l.drop(2).trim()
            val nome = r.substringBefore(' ')
            val d = def(nome) ?: return null
            val resto = r.substringAfter(' ', "").trim()
            return FxUso(chave(nome), d, if (resto.isEmpty()) emptyList() else campos(resto))
        }
        val m = RX_LINHA_INLINE.find(l) ?: return null
        val d = def(m.groupValues[2]) ?: return null
        val cs = campos(m.groupValues[3]).toMutableList()
        if (m.groupValues[1].isNotEmpty() && cs.isNotEmpty()) cs[0] = "— " + cs[0]
        if (m.groupValues[4].isNotEmpty() && cs.isNotEmpty()) cs[cs.size - 1] = cs.last() + m.groupValues[4]
        return FxUso(chave(m.groupValues[2]), d, cs)
    }

    private val SEM_VOZ = setOf(FxTipo.PAUSA, FxTipo.ONDAS, FxTipo.CONTAR, FxTipo.BARRA, FxTipo.PULSO, FxTipo.RELOGIO)

    /** O que o "Ouvir", a busca e as exportações leem desse efeito. */
    fun plano(u: FxUso): String {
        if (u.def.tipo in SEM_VOZ && u.def.tipo != FxTipo.PULSO && u.def.tipo != FxTipo.RELOGIO) return ""
        val cs = u.campos.ifEmpty { u.def.padrao.split('|').filter { it.isNotBlank() } }
        return when (u.def.tipo) {
            FxTipo.TRADUZ, FxTipo.CORRIGE -> cs.lastOrNull().orEmpty()
            FxTipo.JANELA, FxTipo.PAINEL, FxTipo.SISTEMA -> (listOf(u.def.rotulo).filter { it.isNotBlank() } + cs).joinToString(". ")
            FxTipo.CHEFE -> cs.firstOrNull().orEmpty()
            FxTipo.SELO -> u.def.rotulo + cs.joinToString(" ")
            FxTipo.CHAT -> cs.joinToString(". ") { it.substringAfter(':').trim() }
            FxTipo.PULSO, FxTipo.RELOGIO -> cs.joinToString(". ")
            else -> cs.joinToString(". ")
        }.trim()
    }

    /** Texto sem nenhum efeito (resumos, trechos de divulgação): efeitos viram o texto que eles mostram. */
    fun textoSimples(t: String): String = juntarBlocos(t).lines().joinToString("\n") { linha ->
        dividirLinha(linha).joinToString(" ") { p ->
            if (p is FxUso) plano(p) else RX_INLINE.replace(p as String) { m -> if (conhecido(m.groupValues[1])) campos(m.groupValues[2]).last() else m.value }
        }
    }
}
