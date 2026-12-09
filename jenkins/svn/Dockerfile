# Servidor SVN mínimo que simula el SVN del cliente (solo para practicar en local).
FROM alpine:3.20
RUN apk add --no-cache subversion
COPY entrypoint.sh /entrypoint.sh
RUN chmod +x /entrypoint.sh
EXPOSE 3690
ENTRYPOINT ["/entrypoint.sh"]
