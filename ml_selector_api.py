from flask import Flask, request, jsonify
from flask_cors import CORS

app = Flask(__name__)
CORS(app)  # Enable CORS

@app.route('/')
def home():
    return jsonify({
        "message": "ML Selector API is running!", 
        "status": "success",
        "available_endpoints": {
            "GET /": "This page - API status",
            "POST /predict-selector": "Predict CSS selector"
        }
    })

@app.route('/predict-selector', methods=['POST'])
def predict_selector():
    data = request.get_json()
    description = data.get("description", "").lower()

    if "user" in description:
        selector = "#user-name"
    elif "password" in description:
        selector = "#password"
    elif "login" in description:
        selector = "#login-button"
    else:
        selector = ""

    return jsonify({"selector": selector})

if __name__ == '__main__':
    app.run(host='127.0.0.1', port=8000, debug=True)
