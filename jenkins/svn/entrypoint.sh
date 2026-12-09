#!/bin/sh
# Crea el repositorio "catalogo" la primera vez y arranca svnserve.
set -e
REPO=/svn/catalogo

if [ ! -d "$REPO" ]; then
  echo "Creando el repositorio $REPO"
  svnadmin create "$REPO"
  cat > "$REPO/conf/svnserve.conf" <<CONF
[general]
anon-access = none
auth-access = write
password-db = passwd
realm = catalogo
CONF
  printf '[users]\n%s = %s\n' "$SVN_USUARIO" "$SVN_CLAVE" > "$REPO/conf/passwd"
fi

exec svnserve --daemon --foreground --root /svn --listen-port 3690
