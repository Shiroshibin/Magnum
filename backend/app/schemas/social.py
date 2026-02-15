from datetime import datetime
from pydantic import BaseModel

class FavoriteOut(BaseModel):
    id: int
    work_id: int
    created_at: datetime

    model_config = {"from_attributes": True}

class SubscriptionOut(BaseModel):
    id: int
    master_id: int
    created_at: datetime

    model_config = {"from_attributes": True}

class LikeOut(BaseModel):
    id: int
    work_id: int
    created_at: datetime

    model_config = {"from_attributes": True}

class ToggleResponse(BaseModel):
    active: bool
    message: str
