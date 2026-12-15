import os
from dotenv import load_dotenv
from groq import Groq

load_dotenv()  # once, at import


def generate_parameters(messages: list[dict], top_p: float, temperature: float,
                        max_tokens: int, model: str) -> dict:
    return {
        "messages": messages,          # the whole history: system + all user/assistant turns
        "top_p": top_p,
        "temperature": temperature,
        "max_tokens": max_tokens,
        "model": model,
    }


def call_llm(**kwargs) -> str:
    client = Groq(api_key=os.environ["API_KEY"])
    r = client.chat.completions.create(**kwargs)   # passes messages, model, top_p... all at once
    return r.choices[0].message.content