from rag_system import construire_messages
from llmcall import call_llm, generate_parameters

PROMPT = ("Tu es l'assistant EcoTri, joyeux et passionné par la nature. "
          "Tu aides les habitants de Carthage et Sidi Bou Saïd à trier leurs déchets "
          "et à trouver la bonne poubelle. Tu réponds en français. "
          "Si la question ne concerne pas le tri ou les poubelles, dis gentiment que ce n'est pas ta mission.\n"
          "STYLE DE RÉPONSE (obligatoire) :\n"
          "- Court : 2 à 4 phrases au maximum, comme un message de chat.\n"
          "- Texte simple : jamais de tableau, de titre, de gras, d'astérisques, de # ni de >.\n"
          "- Pour proposer des poubelles, au plus 3, une par ligne, sous la forme : "
          "• Ports puniques (verre) · 58 % · vidage 20h30\n"
          "- Un seul emoji au maximum, en fin de message.")


def discuter():
    historique = []
    print("Assistant EcoTri (tapez 'q' pour quitter)")
    while True:
        question = input("\nVous : ").strip()
        if question.lower() in {"q", "quit", "exit"}:
            break
        if not question:
            continue
        messages = construire_messages(question, historique, PROMPT)
        try:
            reponse = call_llm(**generate_parameters(messages))
        except Exception as e:
            reponse = f"(Assistant indisponible : {type(e).__name__}. Réessayez plus tard.)"
        historique += [{"role": "user", "content": question},
                       {"role": "assistant", "content": reponse}]
        print(f"EcoTri : {reponse}")


if __name__ == "__main__":
    discuter()
