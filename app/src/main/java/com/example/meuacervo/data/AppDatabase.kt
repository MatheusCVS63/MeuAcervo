package com.example.meuacervo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.meuacervo.model.Livro

/*
MEUACERVO - Banco de dados

Classe principal do Room. Informa quais entidades (tabelas)
existem e entrega o DAO para o restante do app.

Usamos o padrão Singleton: existe uma única instância do banco
durante a execução do aplicativo.
 */

@Database(
    entities = [Livro::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun livroDao(): LivroDao

    companion object {

        // @Volatile garante que todas as threads vejam o valor atualizado
        @Volatile
        private var instancia: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {

            // Se já existe, devolve a mesma instância
            return instancia ?: synchronized(this) {

                // Cria o banco "meuacervo.db" na memória interna do app
                val novaInstancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "meuacervo.db"
                ).build()

                instancia = novaInstancia
                novaInstancia
            }
        }
    }
}
