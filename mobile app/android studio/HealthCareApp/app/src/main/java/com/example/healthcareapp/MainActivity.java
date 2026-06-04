package com.example.healthcareapp;

import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageButton;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView messagesList;
    private EditText editMessage;
    private ImageButton btnSend;
    private ImageButton backButton;
    private MessageAdapter adapter;
    private ArrayList<Message> messages;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        messagesList = findViewById(R.id.messagesList);
        editMessage = findViewById(R.id.editMessage);
        btnSend = findViewById(R.id.btnSend);
        backButton = findViewById(R.id.backButton);

        messages = new ArrayList<>();
        adapter = new MessageAdapter(messages);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        messagesList.setLayoutManager(layoutManager);
        messagesList.setAdapter(adapter);


        backButton.setOnClickListener(v -> onBackPressed());

        btnSend.setOnClickListener(v -> sendMessage());
        editMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {
        String text = editMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        messages.add(new Message(text, Message.TYPE_USER));
        adapter.notifyItemInserted(messages.size() - 1);
        messagesList.scrollToPosition(messages.size() - 1);

        editMessage.setText("");
        Message loadingMsg = new Message("...", Message.TYPE_BOT);
        messages.add(loadingMsg);
        adapter.notifyItemInserted(messages.size() - 1);
        messagesList.scrollToPosition(messages.size() - 1);

        ApiService api = ApiClient.getService();
        api.chat(new ChatRequest(text)).enqueue(new Callback<ChatResponse>() {
            @Override
            public void onResponse(Call<ChatResponse> call, Response<ChatResponse> response) {
                messages.remove(messages.size() - 1);
                if (response.isSuccessful() && response.body() != null) {
                    String resp = response.body().answer;
                    messages.add(new Message(resp, Message.TYPE_BOT));
                } else {
                    messages.add(new Message("Erreur serveur", Message.TYPE_BOT));
                }
                adapter.notifyDataSetChanged();
                messagesList.scrollToPosition(messages.size() - 1);
            }

            @Override
            public void onFailure(Call<ChatResponse> call, Throwable t) {
                messages.remove(messages.size() - 1);
                messages.add(new Message("Erreur réseau: " + t.getMessage(), Message.TYPE_BOT));
                adapter.notifyDataSetChanged();
                messagesList.scrollToPosition(messages.size() - 1);
            }
        });
    }
}