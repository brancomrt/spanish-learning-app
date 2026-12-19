package com.spanishlearning.app.di

import android.content.Context
import androidx.room.Room
import com.spanishlearning.app.data.database.SpanishLearningDatabase
import com.spanishlearning.app.data.database.dao.AcceptedAnswerDao
import com.spanishlearning.app.data.database.dao.AchievementDao
import com.spanishlearning.app.data.database.dao.CategoryDao
import com.spanishlearning.app.data.database.dao.ConversationChainDao
import com.spanishlearning.app.data.database.dao.DailyChallengeDao
import com.spanishlearning.app.data.database.dao.DictationDao
import com.spanishlearning.app.data.database.dao.ExerciseDao
import com.spanishlearning.app.data.database.dao.FlashcardDao
import com.spanishlearning.app.data.database.dao.GrammarLessonDao
import com.spanishlearning.app.data.database.dao.HintDao
import com.spanishlearning.app.data.database.dao.LevelDao
import com.spanishlearning.app.data.database.dao.ProgressDao
import com.spanishlearning.app.data.database.dao.PronunciationDao
import com.spanishlearning.app.data.database.dao.SrsDao
import com.spanishlearning.app.data.database.dao.StreakDao
import com.spanishlearning.app.data.database.dao.SyncDao
import com.spanishlearning.app.data.database.dao.UserProfileDao
import com.spanishlearning.app.data.database.dao.VocabularyDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module que provê o [SpanishLearningDatabase] e todos os seus DAOs
 * no escopo Singleton da aplicação.
 *
 * Inclui a migration [SpanishLearningDatabase.MIGRATION_1_2] que adiciona as
 * tabelas `srs_cards` e `vocabulary_cards` sem destruir dados existentes.
 *
 * Requisito 9.2: banco de dados Room inicializado como Singleton com
 * DatabaseSeeder chamado de forma assíncrona na inicialização.
 * Requisito 16.2, 18.6: migration para versão 2 com suporte a SRS.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * Cria e fornece o banco de dados Room como Singleton.
     *
     * A migration [SpanishLearningDatabase.MIGRATION_1_2] é registrada explicitamente
     * para preservar dados de usuários ao adicionar as novas tabelas SRS.
     * [fallbackToDestructiveMigration] cobre quaisquer outras transições de esquema
     * não mapeadas durante o desenvolvimento.
     *
     * Requisito 9.2: banco Room configurado como fonte de dados local única.
     */
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): SpanishLearningDatabase {
        return Room.databaseBuilder(
            context,
            SpanishLearningDatabase::class.java,
            SpanishLearningDatabase.DATABASE_NAME
        )
            .addMigrations(
                SpanishLearningDatabase.MIGRATION_1_2,
                SpanishLearningDatabase.MIGRATION_2_3,
                SpanishLearningDatabase.MIGRATION_3_4,
                SpanishLearningDatabase.MIGRATION_4_5,
                SpanishLearningDatabase.MIGRATION_5_6,
                SpanishLearningDatabase.MIGRATION_6_7,
                SpanishLearningDatabase.MIGRATION_7_8
            )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideLevelDao(db: SpanishLearningDatabase): LevelDao = db.levelDao()

    @Provides
    fun provideCategoryDao(db: SpanishLearningDatabase): CategoryDao = db.categoryDao()

    @Provides
    fun provideExerciseDao(db: SpanishLearningDatabase): ExerciseDao = db.exerciseDao()

    @Provides
    fun provideAcceptedAnswerDao(db: SpanishLearningDatabase): AcceptedAnswerDao =
        db.acceptedAnswerDao()

    @Provides
    fun provideHintDao(db: SpanishLearningDatabase): HintDao = db.hintDao()

    @Provides
    fun provideProgressDao(db: SpanishLearningDatabase): ProgressDao = db.progressDao()

    @Provides
    fun provideStreakDao(db: SpanishLearningDatabase): StreakDao = db.streakDao()

    @Provides
    fun provideAchievementDao(db: SpanishLearningDatabase): AchievementDao = db.achievementDao()

    @Provides
    fun provideUserProfileDao(db: SpanishLearningDatabase): UserProfileDao = db.userProfileDao()

    /** Provê [SrsDao] para operações com SRS cards. Requisito 16.2. */
    @Provides
    fun provideSrsDao(db: SpanishLearningDatabase): SrsDao = db.srsDao()

    /** Provê [VocabularyDao] para operações com vocabulary cards. Requisito 16.9. */
    @Provides
    fun provideVocabularyDao(db: SpanishLearningDatabase): VocabularyDao = db.vocabularyDao()

    /** Provê [DailyChallengeDao] para desafios diários. */
    @Provides
    fun provideDailyChallengeDao(db: SpanishLearningDatabase): DailyChallengeDao =
        db.dailyChallengeDao()

    /** Provê [ConversationChainDao] para conversation chains. */
    @Provides
    fun provideConversationChainDao(db: SpanishLearningDatabase): ConversationChainDao =
        db.conversationChainDao()

    // ═══════════════════════════════════════════════════════════════════════
    // v1.28.0 DAOs
    // ═══════════════════════════════════════════════════════════════════════

    /** Provê [FlashcardDao] para flashcards de vocabulário. */
    @Provides
    fun provideFlashcardDao(db: SpanishLearningDatabase): FlashcardDao =
        db.flashcardDao()

    /** Provê [DictationDao] para exercícios de ditado. */
    @Provides
    fun provideDictationDao(db: SpanishLearningDatabase): DictationDao =
        db.dictationDao()

    /** Provê [GrammarLessonDao] para lições de gramática. */
    @Provides
    fun provideGrammarLessonDao(db: SpanishLearningDatabase): GrammarLessonDao =
        db.grammarLessonDao()

    /** Provê [PronunciationDao] para avaliação de pronúncia. */
    @Provides
    fun providePronunciationDao(db: SpanishLearningDatabase): PronunciationDao =
        db.pronunciationDao()

    /** Provê [SyncDao] para sincronização com a nuvem. */
    @Provides
    fun provideSyncDao(db: SpanishLearningDatabase): SyncDao =
        db.syncDao()
}
