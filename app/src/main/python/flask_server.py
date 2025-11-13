from flask import Flask, request, jsonify, render_template_string, send_from_directory, render_template
import hashlib
import hmac
import time
import json
import os
from threading import Thread

base_dir = os.path.dirname(__file__)
template_dir = os.path.join(base_dir, 'templates')
static_dir = os.path.join(base_dir, 'static')
app = Flask(__name__, template_folder=template_dir, static_folder=static_dir)
app.config['SECRET_KEY'] = 'your-secret-key-12345'

# User database
users = {
    'admin': {
        'password': hashlib.sha256('admin123'.encode()).hexdigest(),
        'email': 'admin@example.com',
        'role': 'administrator'
    },
    'user': {
        'password': hashlib.sha256('user123'.encode()).hexdigest(),
        'email': 'user@example.com',
        'role': 'user'
    }
}


@app.route('/')
def index():
    return render_template('login.html')

@app.route('/api/login', methods=['POST'])
def login():
    data = request.get_json()
    username = data.get('username')
    password = data.get('password')
    
    if not username or not password:
        return jsonify({
            'success': False,
            'message': 'Username and password required'
        }), 400
    
    if username not in users:
        return jsonify({
            'success': False,
            'message': 'Invalid credentials'
        }), 401
    
    hashed_password = hashlib.sha256(password.encode()).hexdigest()
    
    if users[username]['password'] != hashed_password:
        return jsonify({
            'success': False,
            'message': 'Invalid credentials'
        }), 401
    
    # Generate token
    timestamp = str(int(time.time()))
    payload = f"{username}:{timestamp}"
    signature = hmac.new(
        app.config['SECRET_KEY'].encode(),
        payload.encode(),
        hashlib.sha256
    ).hexdigest()
    token = f"{payload}:{signature}"
    
    return jsonify({
        'success': True,
        'token': token,
        'username': username,
        'email': users[username]['email']
    })

def start_server(host='127.0.0.1', port=5000):
    """Start Flask server in a thread"""
    app.run(host=host, port=port, debug=False, use_reloader=False)

def run_flask_server():
    """Helper to start Flask in background thread"""
    thread = Thread(target=start_server)
    thread.daemon = True
    thread.start()
    return "Flask server started on http://127.0.0.1:5000"
