Kotlin

package com.smjbento.orcamentosobra

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.widget.*
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {

    private lateinit var layout: LinearLayout
    private lateinit var totalText: TextView
    private lateinit var cliente: EditText
    private lateinit var telefone: EditText
    private lateinit var morada: EditText
    private val linhas = mutableListOf<Triple<EditText, EditText, EditText>>()

    private val azul = 0xFF1769AA.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFFF3F7FC.toInt())
        }

        scroll.addView(layout)
        setContentView(scroll)

        titulo("ORÇAMENTOS OBRA")
        titulo("Dados do cliente")

        cliente = campo("Nome do cliente")
        telefone = campo("Telefone")
        morada = campo("Morada da obra")

        titulo("Trabalhos e serviços")
        adicionarLinha()

        botao("＋ Adicionar trabalho") {
            adicionarLinha()
        }

        titulo("Resumo")
        totalText = TextView(this).apply {
            textSize = 23f
            setTextColor(azul)
            setTypeface(null, Typeface.BOLD)
            text = "Total: 0,00 €"
        }
        layout.addView(totalText)

        botao("GUARDAR ORÇAMENTO") {
            guardar()
        }

        botao("VER ORÇAMENTOS GUARDADOS") {
            mostrarGuardados()
        }
    }

    private fun titulo(texto: String) {
        val t = TextView(this).apply {
            text = texto
            textSize = 20f
            setTextColor(azul)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, 20, 0, 12)
        }
        layout.addView(t)
    }

    private fun campo(texto: String): EditText {
        val e = EditText(this).apply {
            hint = texto
            textSize = 16f
            singleLine = true
            setPadding(14, 8, 14, 8)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }
        val p = LinearLayout.LayoutParams(
            -1, -2
        )
        p.bottomMargin = 10
        layout.addView(e, p)
        return e
    }

    private fun botao(texto: String, acao: () -> Unit) {
        val b = Button(this).apply {
            text = texto
            setTextColor(0xFFFFFFFF.toInt())
            setBackgroundColor(azul)
            setOnClickListener { acao() }
        }
        val p = LinearLayout.LayoutParams(-1, -2)
        p.setMargins(0, 12, 0, 8)
        layout.addView(b, p)
    }

    private fun adicionarLinha() {
        val caixa = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(12, 12, 12, 12)
            setBackgroundColor(0xFFFFFFFF.toInt())
        }

        val descricao = EditText(this).apply {
            hint = "Descrição do trabalho"
        }
        val quantidade = EditText(this).apply {
            hint = "Quantidade"
            inputType = 8194
        }
        val preco = EditText(this).apply {
            hint = "Preço unitário (€)"
            inputType = 8194
        }

        caixa.addView(descricao)
        caixa.addView(quantidade)
        caixa.addView(preco)

        layout.addView(caixa)

        linhas.add(Triple(descricao, quantidade, preco))

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int,
                count: Int, after: Int
            ) {}
            override fun onTextChanged(
                s: CharSequence?, start: Int,
                before: Int, count: Int
            ) {
                atualizarTotal()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        quantidade.addTextChangedListener(watcher)
        preco.addTextChangedListener(watcher)
    }

    private fun atualizarTotal() {
        var total = 0.0
        for (linha in linhas) {
            val q = linha.second.text.toString()
                .replace(",", ".").toDoubleOrNull() ?: 0.0
            val p = linha.third.text.toString()
                .replace(",", ".").toDoubleOrNull() ?: 0.0
            total += q * p
        }
        totalText.text = "Total: %.2f €".format(total)
    }

    private fun guardar() {
        val prefs = getSharedPreferences(
            "orcamentos", MODE_PRIVATE
        )
        val lista = prefs.getString("lista", "") ?: ""

        val texto = buildString {
            append("Cliente: ${cliente.text}\n")
            append("Telefone: ${telefone.text}\n")
            append("Morada: ${morada.text}\n")
            for (linha in linhas) {
                append(
                    "${linha.first.text} | " +
                    "${linha.second.text} x " +
                    "${linha.third.text}\n"
                )
            }
            append(totalText.text)
        }

        val novaLista = if (lista.isEmpty()) {
            texto
        } else {
            "$lista\n\n----------------\n\n$texto"
        }

        prefs.edit().putString("lista", novaLista).apply()

        AlertDialog.Builder(this)
            .setMessage("Orçamento guardado com sucesso!")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun mostrarGuardados() {
        val prefs = getSharedPreferences(
            "orcamentos", MODE_PRIVATE
        )
        val lista = prefs.getString(
            "lista", "Ainda não existem orçamentos."
        )

        AlertDialog.Builder(this)
            .setTitle("Orçamentos guardados")
            .setMessage(lista)
            .setPositiveButton("Fechar", null)
            .show()
    }
}
