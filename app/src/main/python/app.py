# app.py
from flask import Flask, render_template, request, session, redirect, url_for, flash
import os

app = Flask(__name__, template_folder="templates")
app.secret_key = "local-demo-secret-change-in-prod"

# Fake DB
USERS = {"admin": "secret123", "user": "pass456"}

@app.route("/")
def index():
    if session.get("logged_in"):
        return redirect(url_for("home"))
    return redirect(url_for("login"))

@app.route("/login", methods=["GET", "POST"])
def login():
    if request.method == "POST":
        username = request.form.get("username")
        password = request.form.get("password")
        if username in USERS and USERS[username] == password:
            session["logged_in"] = True
            session["username"] = username
            return redirect(url_for("home"))
        else:
            flash("Invalid credentials", "error")
    return render_template("login.html")

@app.route("/home")
def home():
    if not session.get("logged_in"):
        return redirect(url_for("login"))
    return f"<h1>Welcome, {session['username']}!</h1><a href='/logout'>Logout</a>"

@app.route("/logout")
def logout():
    session.clear()
    return redirect(url_for("login"))
def run_server():
    app.run(host="127.0.0.1", port=5000, threaded=True, use_reloader=False)
if __name__ == "__main__":
    app.run(host="127.0.0.1", port=5000, threaded=True)