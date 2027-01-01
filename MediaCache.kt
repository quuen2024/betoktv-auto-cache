
@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package id.betoktv.id

import android.content.Context
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

object MediaCache {

    private const val MAX_CACHE =
        1024L * 1024L * 1024L

    @Volatile
    private var cache: SimpleCache? = null

    fun getCache(context: Context): SimpleCache {
        return cache ?: synchronized(this) {
            cache ?: SimpleCache(
                context.getDir("betoktv_cache", Context.MODE_PRIVATE),
                LeastRecentlyUsedCacheEvictor(MAX_CACHE),
                StandaloneDatabaseProvider(context)
            ).also { cache = it }
        }
    }

    fun factory(context: Context): CacheDataSource.Factory {
        val upstream = DefaultDataSource.Factory(
            context,
            DefaultHttpDataSource.Factory()
        )

        return CacheDataSource.Factory()
            .setCache(getCache(context))
            .setUpstreamDataSourceFactory(upstream)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }
}
