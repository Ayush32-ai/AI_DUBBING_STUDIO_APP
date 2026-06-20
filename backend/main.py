from fastapi import FastAPI, UploadFile, File, BackgroundTasks, HTTPException
from fastapi.middleware.cors import CORSMiddleware
import uvicorn
import uuid
import os
import asyncio
from pydantic import BaseModel
from typing import List, Optional
import logging

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="AI Dubbing Pipeline API")

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Mock DB for tracking jobs
jobs = {}

class DubbingJob(BaseModel):
    id: str
    status: str
    video_url: Optional[str] = None
    dubbed_video_url: Optional[str] = None
    error: Optional[str] = None

@app.get("/")
async def root():
    return {"message": "AI Dubbing Pipeline Backend is Running"}

@app.post("/upload", response_model=DubbingJob)
async def upload_video(background_tasks: BackgroundTasks, file: UploadFile = File(...)):
    job_id = str(uuid.uuid4())
    jobs[job_id] = {"id": job_id, "status": "processing"}

    # Simulate processing in background
    background_tasks.add_task(process_dubbing, job_id, file.filename)

    return jobs[job_id]

@app.get("/status/{job_id}", response_model=DubbingJob)
async def get_status(job_id: str):
    if job_id not in jobs:
        raise HTTPException(status_code=404, detail="Job not found")
    return jobs[job_id]

async def process_dubbing(job_id: str, filename: str):
    try:
        logger.info(f"Starting dubbing process for job {job_id}")

        # 1. Extract Audio (Mock)
        await asyncio.sleep(2)
        logger.info(f"Audio extracted for {job_id}")

        # 2. STT - Whisper (Mock)
        await asyncio.sleep(3)
        logger.info(f"STT completed for {job_id}")

        # 3. Translation (Mock)
        await asyncio.sleep(1)
        logger.info(f"Translation completed for {job_id}")

        # 4. TTS (Mock)
        await asyncio.sleep(3)
        logger.info(f"TTS completed for {job_id}")

        # 5. Merge Audio/Video (Mock)
        await asyncio.sleep(2)
        logger.info(f"Merge completed for {job_id}")

        jobs[job_id]["status"] = "completed"
        jobs[job_id]["dubbed_video_url"] = f"http://example.com/dubbed/{job_id}.mp4"

    except Exception as e:
        logger.error(f"Error processing job {job_id}: {str(e)}")
        jobs[job_id]["status"] = "failed"
        jobs[job_id]["error"] = str(e)

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)
