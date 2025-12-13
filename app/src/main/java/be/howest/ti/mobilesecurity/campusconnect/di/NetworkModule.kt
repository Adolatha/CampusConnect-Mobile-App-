package be.howest.ti.mobilesecurity.campusconnect.di

import android.content.Context
import be.howest.ti.mobilesecurity.campusconnect.core.network.AuthTokenProvider
import be.howest.ti.mobilesecurity.campusconnect.data.remote.CampusConnectApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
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
    private const val BASE_URL = "http://10.0.2.2:5050/api/v1/"
    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    /**
     * Provides OkHttpClient with JWT authentication interceptor.
     *
     * Flow:
     * 1. For each request, check if a JWT token exists in local storage
     * 2. If token exists, add it to the Authorization header as "Bearer {token}"
     * 3. Logging interceptor captures all requests/responses for debugging
     * 4. Network timeout is set to 30 seconds for slow connections
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
        authTokenProvider: AuthTokenProvider
    ): OkHttpClient {
        // Logging interceptor to see network requests/responses in Logcat
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // JWT Authentication interceptor
        val authInterceptor = okhttp3.Interceptor { chain ->
            val originalRequest = chain.request()

            // Get current JWT token from storage
            val token = authTokenProvider.getToken()

            // If token exists, add Authorization header
            val newRequest = if (token != null) {
                originalRequest.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                originalRequest
            }

            chain.proceed(newRequest)
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)      // Add JWT token to requests
            .addInterceptor(loggingInterceptor)   // Log requests for debugging
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Provides AuthTokenProvider to access stored JWT token.
     */
    @Provides
    @Singleton
    fun provideAuthTokenProvider(
        @ApplicationContext context: Context
    ): AuthTokenProvider {
        return AuthTokenProvider(context)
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

