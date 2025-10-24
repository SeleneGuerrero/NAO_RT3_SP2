package org.example;

import org.example.Author;
import org.example.AuthorView;

import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.json.JSONArray;
import org.json.JSONObject;


public class AuthorController {
    private AuthorView view;
    private final String apiKey = "98b61970895ad46c19bfc175014bc2506515fd1271948cbcc353d49ab6ff8840";

    public AuthorController(AuthorView view) {
        this.view = view;
    }

    public void getAuthorData(String authorId) {
        String url = "https://serpapi.com/search.json?engine=google_scholar_author&author_id="
                + authorId + "&api_key=" + apiKey;

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(url);
            CloseableHttpResponse response = client.execute(request);

            if (response.getStatusLine().getStatusCode() == 200) {
                String jsonResponse = EntityUtils.toString(response.getEntity());
                JSONObject json = new JSONObject(jsonResponse);
                JSONObject authorObj = json.getJSONObject("author");

                String name = authorObj.getString("name");

                // === Obtener artículos ===
                JSONArray articlesArray = json.optJSONArray("articles");
                StringBuilder articles = new StringBuilder();
                if (articlesArray != null) {
                    for (int i = 0; i < articlesArray.length(); i++) {
                        JSONObject article = articlesArray.getJSONObject(i);
                        articles.append(article.optString("title", "No title"));
                        if (i < articlesArray.length() - 1) articles.append(", ");
                    }
                } else {
                    articles.append("No articles found");
                }

                // === Obtener coautores ===
                JSONArray coauthorsArray = json.optJSONArray("co_authors");
                StringBuilder coAuthors = new StringBuilder();
                if (coauthorsArray != null) {
                    for (int i = 0; i < coauthorsArray.length(); i++) {
                        JSONObject coauthor = coauthorsArray.getJSONObject(i);
                        coAuthors.append(coauthor.optString("name", "Unknown"));
                        if (i < coauthorsArray.length() - 1) coAuthors.append(", ");
                    }
                } else {
                    coAuthors.append("No co-authors found");
                }

                // === Obtener número total de citas ===
                JSONObject citations = json.getJSONObject("cited_by");
                int totalCitations = citations.getJSONArray("table").getJSONObject(0).getJSONObject("citations").getInt("all");

                // Crear objeto Author y mostrar
                Author author = new Author(name, articles.toString(), coAuthors.toString(), totalCitations);
                view.displayAuthor(author);
            } else {
                view.displayError("HTTP Error: " + response.getStatusLine().getStatusCode());
            }

        } catch (Exception e) {
            view.displayError("Exception: " + e.getMessage());
        }
    }
}

