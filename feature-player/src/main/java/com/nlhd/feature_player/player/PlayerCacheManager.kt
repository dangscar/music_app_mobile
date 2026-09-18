package com.nlhd.feature_player.player

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/*
Nếu không có @Synchronized, một lỗi nghiêm trọng có thể xảy ra:
1.
Luồng A gọi getCache, thấy cache đang là null.
2.
Luồng B cũng gọi getCache ngay lúc đó và cũng thấy cache là null (vì luồng A chưa kịp khởi tạo xong).
3.
Cả hai luồng A và B cùng thực hiện dòng lệnh SimpleCache(...).
4.
Hậu quả: ExoPlayer sẽ tung ra lỗi SimpleCache.CacheException vì bạn không được phép mở hai bộ nhớ đệm (cache) trên cùng một thư mục cùng lúc.

3. Cơ chế hoạt động
•
Khi một luồng đi vào hàm, nó sẽ lấy một cái "khóa" (lock) của object PlayerCacheManager.
•
Tất cả các luồng khác muốn vào bất kỳ hàm nào có @Synchronized của object này đều phải đợi luồng kia trả lại "khóa".
•
Điều này đảm bảo biến cache chỉ được khởi tạo đúng một lần duy nhất, an toàn ngay cả khi ứng dụng có nhiều tác vụ chạy song song.
 */
@UnstableApi
object PlayerCacheManager {
    private var cache: Cache? = null
    private var dataSourceFactory: DataSource.Factory? = null

    @Synchronized
    fun getCache(context: Context): Cache {
        if (cache == null) {
            val cacheDir = File(context.cacheDir, "music_cache")
            val evictor = LeastRecentlyUsedCacheEvictor(500 * 1024 * 1024) // 500MB
            cache = SimpleCache(cacheDir, evictor, StandaloneDatabaseProvider(context))
        }
        return cache!!
    }

    @Synchronized
    fun getDataSourceFactory(context: Context): DataSource.Factory {
        if (dataSourceFactory == null) {
            val httpDataSourceFactory = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)
                .setConnectTimeoutMs(15000)
                .setReadTimeoutMs(15000)

            dataSourceFactory = CacheDataSource.Factory()
                .setCache(getCache(context))
                .setUpstreamDataSourceFactory(httpDataSourceFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        }
        return dataSourceFactory!!
    }
}
