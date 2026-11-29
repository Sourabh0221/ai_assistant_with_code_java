package com.substring.studyhelper;

import com.substring.studyhelper.payloads.ChatRequest;
import com.substring.studyhelper.payloads.ChatResponse;
import com.substring.studyhelper.payloads.Choice;
import com.substring.studyhelper.payloads.Message;
import com.substring.studyhelper.service.AiClient;
import com.substring.studyhelper.service.impl.GeminiClient;
import com.substring.studyhelper.service.impl.OllamaClient;
import com.substring.studyhelper.service.impl.OpenAiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        System.out.println( "Hello World!" );
        final String API_KEY = System.getenv("API_KEY");

        AiClient aiClient =new OllamaClient();

        Scanner scanner = new Scanner(System.in);
        System.out.println("===================");
        System.out.println("Study bot");
        System.out.println("===================");

        while (true)
        {
            System.out.println("you:");
            String input = scanner.nextLine();


            if(input.equals("exit") || input.equals("quit"))
            {
                System.out.println("Study Bot : Thank you and happy learning");
                System.out.println("Study Bot : Bye");
                break;
            }

            List<Message> messages = new ArrayList<>();

            messages.add(
                    new Message("system","You are a expert tutor who is specialized in Java and a very example oriented teacher")

            );
            messages.add(new Message("user",input));

            ChatResponse response = aiClient.chat(messages);

            String choice = response.choices().getFirst().message().content();

            var chatRequest = new ChatRequest(
                    "gpt-4o-mini",
                    List.of(new Message("user", input))
            );


            System.out.println("Study Bot : " + choice);
        }
    }
}
