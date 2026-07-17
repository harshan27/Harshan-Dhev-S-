"""Offline textbook study assistant.

Uses only local services after their models/programs have been installed:
  * Tesseract OCR: reads textbook images
  * SentenceTransformers: finds relevant textbook passages
  * Ollama: generates the study answer
"""
from __future__ import annotations

import json
import os
from pathlib import Path
from uuid import uuid4

# Enforce local-only behaviour before loading the embedding library. Models must
# be placed in the local cache during the one-time setup described in README.
os.environ["HF_HUB_OFFLINE"] = "1"
os.environ["TRANSFORMERS_OFFLINE"] = "1"
os.environ["TOKENIZERS_PARALLELISM"] = "false"

import faiss
import numpy as np
import ollama
import pytesseract
import streamlit as st
from PIL import Image
from sentence_transformers import SentenceTransformer

APP_DIR = Path(__file__).parent
LIBRARY_DIR = APP_DIR / "library"
INDEX_PATH = LIBRARY_DIR / "textbook.index"
RECORDS_PATH = LIBRARY_DIR / "passages.json"
EMBEDDING_MODEL = "all-MiniLM-L6-v2"  # downloaded once, then works offline
OLLAMA_MODEL = "qwen3.5:9b"          # replace with any model already in Ollama

# Set TESSERACT_CMD if Tesseract was installed outside Windows PATH.
if os.environ.get("TESSERACT_CMD"):
    pytesseract.pytesseract.tesseract_cmd = os.environ["TESSERACT_CMD"]

LIBRARY_DIR.mkdir(exist_ok=True)


@st.cache_resource
def embedder() -> SentenceTransformer:
    return SentenceTransformer(EMBEDDING_MODEL, local_files_only=True)


def split_text(text: str, words_per_chunk: int = 180) -> list[str]:
    words = text.split()
    return [" ".join(words[i:i + words_per_chunk]) for i in range(0, len(words), words_per_chunk)]


def load_library():
    if not (INDEX_PATH.exists() and RECORDS_PATH.exists()):
        return None, []
    return faiss.read_index(str(INDEX_PATH)), json.loads(RECORDS_PATH.read_text(encoding="utf-8"))


def save_library(index, records):
    faiss.write_index(index, str(INDEX_PATH))
    RECORDS_PATH.write_text(json.dumps(records, ensure_ascii=False, indent=2), encoding="utf-8")


def add_to_library(text: str, source: str) -> int:
    chunks = split_text(text)
    if not chunks:
        return 0
    model = embedder()
    vectors = model.encode(chunks, normalize_embeddings=True).astype("float32")
    index, records = load_library()
    if index is None:
        index = faiss.IndexFlatIP(vectors.shape[1])
    index.add(vectors)
    records.extend({"id": str(uuid4()), "source": source, "text": chunk} for chunk in chunks)
    save_library(index, records)
    return len(chunks)


def ocr_image(image_file) -> str:
    """Read an uploaded page completely locally with Tesseract."""
    page = Image.open(image_file).convert("RGB")
    # This fits a typical printed textbook page. Adjust for unusual layouts.
    return pytesseract.image_to_string(page, config="--psm 3").strip()


def retrieve(question: str, count: int = 4) -> list[dict]:
    index, records = load_library()
    if index is None or not records:
        return []
    vector = embedder().encode([question], normalize_embeddings=True).astype("float32")
    _, ids = index.search(vector, min(count, len(records)))
    return [records[i] for i in ids[0] if i >= 0]


def answer(question: str, passages: list[dict]) -> str:
    context = "\n\n".join(f"[Source: {p['source']}]\n{p['text']}" for p in passages)
    prompt = f"""You are a careful, encouraging study tutor. Answer using ONLY the textbook excerpts below.
If the excerpts do not contain the answer, say: 'I cannot find that in the uploaded textbook.'
Explain clearly for a student. Then give a short 'Check yourself' question.

TEXTBOOK EXCERPTS:
{context}

STUDENT QUESTION: {question}
"""
    response = ollama.chat(model=OLLAMA_MODEL, messages=[{"role": "user", "content": prompt}])
    return response["message"]["content"]


st.set_page_config(page_title="Offline Study Buddy", page_icon="📚")
st.title("📚 Offline Study Buddy")
st.caption("Your images, text, search index, and AI answers stay on this computer. No cloud service is used.")

with st.sidebar:
    st.header("Add textbook material")
    images = st.file_uploader("Upload textbook page images", type=["png", "jpg", "jpeg"], accept_multiple_files=True)
    if st.button("Read and add pages", disabled=not images):
        total = 0
        unreadable = []
        with st.spinner("Reading pages and building your private study library…"):
            for image_file in images:
                try:
                    text = ocr_image(image_file)
                    if text:
                        total += add_to_library(text, image_file.name)
                    else:
                        unreadable.append(image_file.name)
                except pytesseract.TesseractNotFoundError:
                    st.error("Tesseract OCR was not found. Install it, or set the TESSERACT_CMD environment variable.")
                    st.stop()
        st.success(f"Added {total} searchable passages.")
        if unreadable:
            st.warning("No readable text found in: " + ", ".join(unreadable))

    index, records = load_library()
    st.caption(f"Study library: {len(records)} passages")
    if st.checkbox("I understand this permanently clears my local study library"):
        if st.button("Clear study library"):
            INDEX_PATH.unlink(missing_ok=True)
            RECORDS_PATH.unlink(missing_ok=True)
            st.success("The local study library has been cleared.")
            st.rerun()

st.subheader("Ask about your textbook")
question = st.text_input("For example: Explain photosynthesis in simple words.")
if st.button("Study", type="primary", disabled=not question):
    passages = retrieve(question)
    if not passages:
        st.warning("Upload one or more textbook pages first.")
    else:
        try:
            with st.spinner("Thinking locally…"):
                st.write(answer(question, passages))
            with st.expander("Textbook passages used"):
                for passage in passages:
                    st.caption(passage["source"])
                    st.write(passage["text"])
        except Exception as error:
            st.error(f"Local model could not answer: {error}")
            st.info(f"Make sure Ollama is running and the '{OLLAMA_MODEL}' model is installed locally.")
