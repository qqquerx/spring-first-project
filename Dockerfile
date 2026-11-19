FROM ubuntu:latest
LABEL authors="arsin"

ENTRYPOINT ["top", "-b"]