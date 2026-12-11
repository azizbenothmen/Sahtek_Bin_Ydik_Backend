FROM python:3.10.21-alpine3.23

WORKDIR /code

COPY requirements.txt .

RUN pip install -r requirements.txt

COPY . . 

ENTRYPOINT [ "py capteur.py " ]