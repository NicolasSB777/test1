package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity() {

    // 1. Declaramos a variável que vai controlar a referência do banco de dados
    private lateinit var bancoOnline: DatabaseReference

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 2. Vinculamos os componentes visuais do XML aqui no Kotlin
        val campoCpf = findViewById<EditText>(R.id.campoCpf)
        val botaoBuscar = findViewById<Button>(R.id.botaoBuscar)
        val textoResultado = findViewById<TextView>(R.id.textoResultado)

        // 3. Inicializamos o Firebase apontando para a tabela/nó "entregas" que criou no site
        bancoOnline = FirebaseDatabase.getInstance().getReference("entregas")

        // 4. Configuração do clique do botão para buscar os dados na nuvem
        botaoBuscar.setOnClickListener {
            val cpfDigitado = campoCpf.text.toString().trim()

            if (cpfDigitado.isEmpty()) {
                textoResultado.text = "Por favor, digite um CPF."
                return@setOnClickListener
            }

            textoResultado.text = "A ligar ao banco em nuvem..."

            // 5. Fazemos a busca na internet pelo CPF específico
            bancoOnline.child(cpfDigitado).get().addOnSuccessListener { snapshot ->
                if (snapshot.exists()) {
                    // Puxamos os dados exatamente com os mesmos nomes que guardou no Firebase
                    val destino = snapshot.child("destino").value.toString()
                    val km = snapshot.child("kmRodados").value.toString()
                    val status = snapshot.child("localizacaoAtual").value.toString()

                    // Mostramos o resultado formatado no TextView da tela
                    textoResultado.text = """
                        📦 Encomenda Encontrada (Online)!
                        ----------------------------------
                        CPF Remetente: $cpfDigitado
                        Destino: $destino
                        KM Rodados: $km km
                        Status Atual: $status
                    """.trimIndent()
                } else {
                    // Se o CPF não existir na árvore do Firebase
                    textoResultado.text = "Nenhuma encomenda localizada para o CPF: $cpfDigitado"
                }
            }.addOnFailureListener { erro ->
                // Caso ocorra uma falha de rede ou falta de permissão (regras do Firebase em false)
                textoResultado.text = "Erro ao conectar com o servidor: ${erro.message}"
            }
        }
    }
}