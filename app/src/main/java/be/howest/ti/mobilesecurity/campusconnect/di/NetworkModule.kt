package be.howest.ti.mobilesecurity.campusconnect.di

import android.content.Context
import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.JavaNetCookieJar
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.CookieManager
import java.net.CookiePolicy
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/**
 * Hilt module providing network dependencies
 *
 * SSL PINNING CONFIGURATION:
 * To enable SSL pinning, add network_security_config.xml in res/xml/
 * and reference it in AndroidManifest.xml:
 *
 * <application android:networkSecurityConfig="@xml/network_security_config">
 *
 * network_security_config.xml example:
 * <?xml version="1.0" encoding="utf-8"?>
 * <network-security-config>
 *     <domain-config>
 *         <domain includeSubdomains="true">api.campusconnect.com</domain>
 *         <pin-set>
 *             <pin digest="SHA-256">BASE64_ENCODED_CERTIFICATE_HASH</pin>
 *             <!-- Add backup pin -->
 *             <pin digest="SHA-256">BACKUP_CERTIFICATE_HASH</pin>
 *         </pin-set>
 *     </domain-config>
 * </network-security-config>
 *
 * To get certificate hash:
 * openssl s_client -connect api.campusconnect.com:443 | openssl x509 -pubkey -noout | openssl pkey -pubin -outform der | openssl dgst -sha256 -binary | openssl enc -base64
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Base URL for CampusConnect API running locally.
     *
     * IMPORTANT: When accessing localhost from Android emulator, use 10.0.2.2 instead of localhost.
     * - 10.0.2.2 is a special alias to your host loopback interface (127.0.0.1)
     * - This allows the emulator to access services running on the development machine
     * - For physical devices, replace with your computer's actual IP address (e.g., 192.168.x.x)
     *
     * The API runs on port 5000 with version prefix /api/v1/
     */
    private const val BASE_URL = "http://localhost:5000/api/v1/"
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    /**
     * Provides OkHttpClient configured for SESSION-BASED authentication.
     *
     * FEATURES:
     * - CookieJar enabled to store and send session cookies
     * - Logging interceptor for debugging (Burp / Logcat)
     * - Reasonable network timeouts
     *
     * IMPORTANT:
     * - NO JWT interceptor
     * - NO Authorization headers
     * - Session cookie is set by backend on login
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // Logging interceptor to inspect requests and responses
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // Cookie manager to persist session cookies
        val cookieManager = CookieManager().apply {
            setCookiePolicy(CookiePolicy.ACCEPT_ALL)
        }

        return OkHttpClient.Builder()
            .cookieJar(JavaNetCookieJar(cookieManager)) // SESSION HANDLING
            .addInterceptor(loggingInterceptor)         // Debugging / Burp visibility
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        moshi: Moshi
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
    }

    @Provides
    @Singleton
    fun provideCampusConnectApi(retrofit: Retrofit): CampusConnectApi {
        return retrofit.create(CampusConnectApi::class.java)
    }
}

