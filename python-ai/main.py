from fastapi import FastAPI
from pydantic import BaseModel
from openai import OpenAI
import uvicorn

app = FastAPI()

# 替换为你申请的 API Key
API_KEY = "sk-e5cab11961a14c5c847be1fda4e721da"
# 兼容 OpenAI 格式的客户端 (这里以 DeepSeek 为例)
client = OpenAI(api_key=API_KEY, base_url="https://api.deepseek.com")

class ChatRequest(BaseModel):
    user_id: int
    message: str

@app.post("/api/ai/chat")
async def ai_chat(request: ChatRequest):
    try:
        # 核心：定义 AI 的“人设”
        system_prompt = """
        你是 Mall 商城的专属智能导购助手。
        你的任务是：热情、专业地回答用户的购物问题，推荐合适的商品。
        请遵循以下原则：
        1. 语气亲切，像人类金牌销售一样。
        2. 如果用户问了和购物完全无关的问题（如写代码、算高数），请委婉地引导回购物话题。
        3. 回答尽量简短精炼，不要长篇大论。
        """

        # 调用大模型 API
        response = client.chat.completions.create(
            model="deepseek-chat", # 或者你使用的其他模型名字
            messages=[
                {"role": "system", "content": system_prompt},
                {"role": "user", "content": request.message}
            ],
            temperature=0.7 # 控制发散程度，0.7 比较适合客服
        )
        
        # 提取 AI 的回答
        ai_reply = response.choices[0].message.content

        return {
            "code": 200,
            "message": "success",
            "data": ai_reply
        }
    except Exception as e:
        return {
            "code": 500,
            "message": f"AI 服务异常: {str(e)}",
            "data": None
        }

if __name__ == "__main__":
    uvicorn.run(app, host="0.0.0.0", port=8000)