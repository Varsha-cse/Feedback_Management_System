from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from textblob import TextBlob
from typing import Optional

app = FastAPI(
    title="IFET Smart Feedback AI",
    description="Advanced AI-powered Feedback Analysis System",
    version="2.0"
)

class FeedbackRequest(BaseModel):
    comments: str = Field(min_length=2, max_length=1500)
    course: Optional[str] = None


CATEGORIES = {
    "Teaching": ["teaching", "lecture", "explanation", "class"],
    "Faculty": ["faculty", "teacher", "professor", "staff"],
    "Infrastructure": ["lab", "classroom", "library", "wifi", "building"],
    "Course": ["course", "syllabus", "subject", "curriculum"]
}

EMOTIONS = {
    "Satisfied": ["excellent", "helpful", "wonderful", "satisfied"],
    "Frustrated": ["angry", "frustrated", "irritated"],
    "Disappointed": ["disappointed", "boring", "poor", "upset"],
    "Appreciative": ["thank", "thanks", "grateful", "supportive"]
}


def detect_category(text):
    text = text.lower()

    for category, keywords in CATEGORIES.items():
        if any(word in text for word in keywords):
            return category

    return "General Feedback"


def detect_emotion(text):
    text = text.lower()

    for emotion, keywords in EMOTIONS.items():
        if any(word in text for word in keywords):
            return emotion

    return "Neutral"


def analyze_sentiment(text):
    polarity = TextBlob(text).sentiment.polarity

    if polarity > 0.1:
        sentiment = "Positive"
    elif polarity < -0.1:
        sentiment = "Negative"
    else:
        sentiment = "Neutral"

    return sentiment, round(abs(polarity), 2)


def generate_suggestion(sentiment, category):
    if sentiment == "Negative":
        return f"Review {category} performance and prepare an improvement plan."

    if sentiment == "Neutral":
        return f"Collect additional feedback about {category}."

    return f"Maintain the positive performance in {category}."


@app.get("/")
def home():
    return {
        "system": "IFET Smart Feedback AI",
        "version": "2.0",
        "status": "Running"
    }


@app.get("/health")
def health():
    return {"status": "healthy"}


@app.post("/analyze")
def analyze_feedback(data: FeedbackRequest):

    text = data.comments.strip()

    if len(text) < 2:
        raise HTTPException(
            status_code=400,
            detail="Please enter valid feedback."
        )

    sentiment, confidence = analyze_sentiment(text)
    category = detect_category(text)
    emotion = detect_emotion(text)

    return {
        "feedback": text,
        "course": data.course,
        "sentiment": sentiment,
        "emotion": emotion,
        "category": category,
        "confidence_score": confidence,
        "improvement_suggestion": generate_suggestion(
            sentiment, category
        )
    }