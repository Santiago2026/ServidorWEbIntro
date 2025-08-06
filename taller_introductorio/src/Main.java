import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.nio.Buffer;
import java.net.Socket;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;


public class Main {
    public static void main(String[] args) throws IOException {


        Main main = new Main();
        main.init();

    }
        
    
    //server.close();
    //System.out.println("Servidor cerrado");
        
        // Si quieres que el servidor siga escuchando, puedes comentar las siguientes dos líneas
        // isAlive = false; // Para detener el servidor después de una conexión
        // server.close(); // Cerrar el servidor después de una conexión

    

    public void init() throws IOException {
        //Proceso de inicialización del servidor
        var server= new ServerSocket(8080);
        // Creamos un servidor que escucha en el puerto 8000
        var isAlive = true; // Variable para controlar el ciclo de espera del servidor
        System.out.println("Servidor iniciado en el puerto 8080");
        
        // Bucle para aceptar conexiones de clientes
        while (isAlive) {
            System.out.println("Esperando cliente...");
        
            var socket = server.accept();
            System.out.println("Cliente conectado desde: " + socket.getInetAddress().getHostAddress());
            dispatchWorker(socket);
        }
    }

    public void dispatchWorker(Socket socket) throws IOException {
        new Thread(() -> {
            // Este es el hilo que maneja la solicitud del cliente
            // Colocamos el try porque si ocurre un error, queremos manejarlo adecuadamente y ademas como es un proceso aparte no podemos mandar la excepcion a otros 

            try {
                // Aquí se maneja la solicitud del cliente
                System.out.println("Manejando solicitud del cliente en el hilo: " + Thread.currentThread().getName());
                handledRequest(socket);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
    
        }).start();


    }

    public void handledRequest(Socket socket) throws IOException {

        // Este es el metodo que maneja la peticion del cliente
        
        var writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        // Vamos a enviar un mensaje al cliente Y LO HACER POR MEDIO DE ESTE BUFFER 

        var reader = new BufferedReader(new java.io.InputStreamReader(socket.getInputStream()));
        // Vamos a leer la peticion del cliente

        String line;
        while((line = reader.readLine()) != null && !line.isEmpty()) {
            // Mientras haya lineas que leer y no esten vacias
            
            if(line.startsWith("GET")){
                System.out.println("LLego aqui bien");
                // Si la linea empieza con GET, significa que es una peticion HTTP
                // Vamos a extraer la ruta de la peticion para eso hacemos split 
                var hola= line.split( " ")[1];
                System.out.println(hola.replace("/", ""));
                sendResponse(socket, hola.replace("/", ""));
                // Leemos la peticion del cliente
            System.out.println("Petición del cliente: " + line);

            }
            

        }

    
    }

    public void sendResponse(Socket socket, String resources) throws IOException {
        // Este es el metodo que envia la respuesta al cliente

        var file = new File("");
        System.out.println(file.getAbsolutePath());
        
        var file2 = new File("./resources/" + resources);
        System.out.println(file2.exists());

        var writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));

        OutputStream out = socket.getOutputStream();
        // Creamos un OutputStream para enviar la respuesta al cliente y poder enviar imagenes o archivos binarios

        if (!file2.exists()) {
            String notFoundContent = "<html><body><h1>404 - Recurso no encontrado</h1></body></html>";

            writer.write("HTTP/1.0 404 Not Found\r\n");
            writer.write("Content-Type: text/html; charset=UTF-8\r\n");
            writer.write("Content-Length: " + notFoundContent.length() + "\r\n");
            writer.write("Connection: close\r\n");
            writer.write("\r\n");

            writer.write(notFoundContent);

            writer.close();
            socket.close();
        }else{

            var fis = new FileInputStream(file2);
            var br = new BufferedReader(new InputStreamReader(fis)); 

            String contentType;
                if (resources.endsWith(".html")) {
                    contentType = "text/html";
                } else if (resources.endsWith(".jpg") || resources.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (resources.endsWith(".gif")) {
                    contentType = "image/gif";
                }else{
                    contentType = "application/octet-stream"; // Tipo de contenido genérico
                }
            
            writer.write("HTTP/1.0 200 OK\r\n");
            // Indicar que el contenido es HTML y llego bien
            writer.write("Content-Type: " + contentType + "\r\n");
            // Indicar que el contenido es UTF-8 y saber que es, en este caso es HTML
            writer.write("Content-Length: " + file2.length() + "\r\n");
            // Mira las cabeceras que se envian al cliente 
            writer.write("Connection: close\r\n");
            // Indicar que el contenido es HTML y llego bien
            writer.write("\r\n");
            // Esto es un salto de linea, para indicar que las cabeceras han terminado
            writer.flush();// Aseguramos que se envíe todo el contenido al cliente

            // Enviamos las cabeceras de la respuesta al cliente
            // Ahora vamos a enviar el contenido del archivo al cliente

            if (contentType.startsWith("txt") || contentType.startsWith("html")) {
                // Si el contenido es texto, lo leemos y lo enviamos como texto
                String line;
                StringBuilder content = new StringBuilder();

            

                while ((line = br.readLine()) != null) {
                    // Leemos el contenido del archivo linea por linea
                    content.append(line).append("\n");
                }
        
                
                String fileContent = content.toString();
                br.close();

                // Ahora vamos a enviar el contenido HTML
                writer.write(fileContent);
                writer.close(); // Cerramos el escritor
                socket.close();// Cerramos el socket
                
            } else if (contentType.startsWith("image/")) {
                // Si el contenido es una imagen, la enviamos como bytes
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush(); // Aseguramos que se envíe todo el contenido al cliente
                fis.close();
                out.close();
                socket.close();
            } else {
                // Para otros tipos de archivos, los enviamos como bytes
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = fis.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                out.flush(); // Aseguramos que se envíe todo el contenido al cliente
                fis.close();
                out.close();
                socket.close();
            }
            
        }
        
    }

}

//El servidor web es un programa , que provee servicios por medio de urls
// el servidor web esta compuesto del dispatcher, el worker y el handler, la carpeta resources es donde 
//se guardan los archivos que el servidor web va a servir, en este caso es un archivo HTML, pero puede ser cualquier tipo de archivo, como CSS, JS, etc.

// El servidor de aplicaciones es un programa tiene una capa de logica a comparacion del servidor web



