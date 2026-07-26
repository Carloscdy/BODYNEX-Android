package com.healthapp.bodynex.api;

import androidx.annotation.NonNull;
import com.healthapp.bodynex.utils.SessionManager;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {

    private final SessionManager session;

    public AuthInterceptor(SessionManager session) {
        this.session = session;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request original = chain.request();
        String token = session.getToken();
        String path = original.url().encodedPath();

        // Public auth endpoints get NO token — EXCEPT fcm-token, which needs it.
        boolean isPublicAuth = path.contains("/api/auth/") && !path.contains("/fcm-token");

        if (token == null || isPublicAuth) {
            return chain.proceed(original);
        }
        Request authed = original.newBuilder()
                .header("Authorization", "Bearer " + token)
                .build();
        return chain.proceed(authed);
    }
}
