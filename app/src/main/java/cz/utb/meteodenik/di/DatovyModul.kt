package cz.utb.meteodenik.di

import android.content.Context
import androidx.room.Room
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.Nastaveni
import cz.utb.meteodenik.data.UlozeneNastaveni
import cz.utb.meteodenik.data.local.MeteoDatabaze
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import cz.utb.meteodenik.data.remote.Sit
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DatovyModul {
    @Binds
    @Singleton
    abstract fun repository(impl: MeteoRepositoryImpl): MeteoRepository

    @Binds
    abstract fun nastaveni(impl: UlozeneNastaveni): Nastaveni

    companion object {
        @Provides
        @Singleton
        fun databaze(@ApplicationContext context: Context): MeteoDatabaze =
            Room.databaseBuilder(context, MeteoDatabaze::class.java, "meteodenik.db").build()

        @Provides
        fun dao(databaze: MeteoDatabaze) = databaze.mestoDao()

        @Provides
        fun meteoApi(): MeteoApi = Sit.meteoApi

        @Provides
        fun geoApi(): GeoApi = Sit.geoApi
    }
}
