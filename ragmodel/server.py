"""
Small local server so the JavaFX app can use the Python chatbot.
Java sends   POST http://127.0.0.1:5005/chat   {"question": "...", "historique": [...]}
and gets     {"reponse": "..."}
Only the standard library: no Flask/FastAPI to install.
"""
import json
from http.server import BaseHTTPRequestHandler, HTTPServer

from main import PROMPT
from rag_system import construire_messages
from llmcall import call_llm, generate_parameters

PORT = 5005
# repeated next to each question: models follow a rule placed here far better than at the top
RAPPEL = ("\n\n[Consigne : réponds en 2 à 4 phrases courtes, texte simple sans tableau ni gras. "
          "Si la question est générale (recyclage, nature, bavardage), réponds-y directement, sans citer de poubelle. "
          "Si on cherche où jeter quelque chose, propose au plus 3 poubelles de la liste, "
          "une par ligne : • Lieu (type) · remplissage · vidage. "
          "N'invente aucun lieu, magasin ou point de collecte absent de la liste. "
          "Si c'est une vraie question, termine par une ligne qui commence par « Fun fact : » avec une phrase de sensibilisation nouvelle, "
          "vraie et sans chiffre : l'effet des déchets sur la nature ou un bienfait du recyclage.]")


class Chat(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/chat":
            self.send_error(404)
            return
        donnees = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        question = donnees["question"]
        historique = donnees.get("historique", [])

        messages = construire_messages(question, historique, PROMPT)
        messages[-1]["content"] += RAPPEL  # only in what is sent; the history keeps the plain question
        try:
            # gpt-oss thinks before answering, so max_tokens needs room for both
            reponse = call_llm(**generate_parameters(messages, 1.0, 0.4, 2048, "openai/gpt-oss-120b"))
        except Exception as e:
            reponse = f"(Assistant indisponible : {type(e).__name__}. Réessayez plus tard.)"

        corps = json.dumps({"reponse": reponse}, ensure_ascii=False).encode("utf-8")
        self.send_response(200)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(corps)))
        self.end_headers()
        self.wfile.write(corps)

    def log_message(self, *args):
        pass  # keep the console quiet


if __name__ == "__main__":
    print(f"Chatbot Toong prêt sur http://127.0.0.1:{PORT}/chat", flush=True)
    HTTPServer(("127.0.0.1", PORT), Chat).serve_forever()
