package com.example.gramswaraj;

import android.util.Log; // Ha import visru nako
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.java.GenerativeModelFutures;
import com.google.ai.client.generativeai.type.Content;
import com.google.ai.client.generativeai.type.GenerateContentResponse;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import java.util.concurrent.Executors;

public class GeminiAIHandler {

    private static final String API_KEY = "AIzaSyCfXDlfQlHWofBZ7JN1UA90UAtb3pZdoxg";
    private static final String TAG = "GeminiDebug"; // Debugging sathi tag

    public interface AIResponseCallback {
        void onResult(String response);
        void onError(Throwable t);
    }

    public static void checkNoticeLegal(String noticeText, AIResponseCallback callback) {
        GenerativeModel gm = new GenerativeModel("gemini-2.5-flash", API_KEY);
        GenerativeModelFutures model = GenerativeModelFutures.from(gm);

        String prompt = "Tu ek expert Indian Lawyer aahes. Khali dileli notice vach: '" + noticeText + "'. " +
                "Jar hi notice official, welfare-related ani legal asel, tar fakt 'LEGAL' mhan. " +
                "Jar yaat dhamki (threat), shivigal (abuse), kiva illegal kaam asel, tar fakt 'ILLEGAL' mhan. " +
                "Instruction: Reply ONLY with one word: 'LEGAL' or 'ILLEGAL'. Do not use sentences.";

        Content content = new Content.Builder().addText(prompt).build();
        ListenableFuture<GenerateContentResponse> response = model.generateContent(content);

        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String aiReply = result.getText();

                // LOGCAT MADHE BGH: Ithe disel AI ne kay pathavla
                Log.d(TAG, "AI cha Reply: " + aiReply);

                if (aiReply != null && !aiReply.isEmpty()) {
                    String cleanReply = aiReply.trim().toUpperCase();

                    if (cleanReply.contains("LEGAL") && !cleanReply.contains("ILLEGAL")) {
                        callback.onResult("LEGAL");
                    } else if (cleanReply.contains("ILLEGAL")) {
                        callback.onResult("ILLEGAL");
                    } else {
                        // Jar AI ne 'Legal/Illegal' sodyun dusrach kahi dila tar
                        Log.e(TAG, "Unexpected String: " + cleanReply);
                        callback.onResult("ILLEGAL");
                    }
                } else {
                    callback.onResult("ILLEGAL");
                }
            }

            @Override
            public void onFailure(Throwable t) {
                Log.e(TAG, "AI Error: " + t.getMessage());
                callback.onError(t);
            }
        }, Executors.newSingleThreadExecutor());
    }
}