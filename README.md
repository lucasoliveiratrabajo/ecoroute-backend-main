# ecoroute-backend

DOCUMENTATION!
if running locally: http://localhost:8080/api/doc
from server: http://nattech.fib.upc.edu:40420/api/doc

how to clone:
1. checkear si ya tienes clave:
    ls -al ~/.ssh

2. generar ssh key si no lo tienes:
   ssh-keygen -t ed25519 -C "your_email@example.com"

3. enter a todo, a no ser que sepas lo que haces

4. ver tu llave:
   cat ~/.ssh/id_ed25519.pub

5. añadir llave a github:
   https://github.com/settings/keys

6. clonar repo o meter el URL directamente desde IntelliJ:
   git clone git@github.com:pes2526q1-2x-gei-upc/ecoroute-backend.git

Para tester codigo de forma local: 
    ./gradlew bootRun
    //http://localhost:8080/api_path
