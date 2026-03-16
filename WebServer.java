package lab3;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class WebServer {
  public static void main(String[] args) throws Exception {
    if (args.length != 1) {
      System.out.println("Required arguments: <port>");
      return;
    }
    int serverPort = Integer.parseInt(args[0]);

    /*
     * create server socket that is assigned the serverPort (6789)
     * We will listen on this port for connection request from clients
     */
    ServerSocket serverSocket = new ServerSocket(serverPort);
    System.out.println("Server is ready and listening on port " + serverPort + "...");

    try {
      Socket connectionSocket = serverSocket.accept();
      while (connectionSocket.isConnected()) {
        // accept connection from connection queue

        // create read stream to get input
        BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));
        String incomingRequest = inFromClient.readLine();

        // parse the request
        if (incomingRequest != null) {
          String requestResource = incomingRequest.split(" ")[1];

          if (requestResource.equals("/favicon.ico")) {
            connectionSocket.close();
            continue;
          }

          // process input, change the case
          String responseHeaders = "HTTP/1.1 200 OK\r\n";
          byte[] responseBody = new byte[0];

          if (requestResource.equals("/")) {
            byte[] welcomeMessage = "Hello Hello".getBytes();

            responseHeaders += "Server: Kevin Ngo's local server\r\n";
            responseHeaders += "Content-Type: text/plain\r\n";
            responseHeaders += "Content-Length: " + welcomeMessage.length + "\r\n\r\n";

            // convert string to bytes
            responseBody = welcomeMessage;
          } else {
            Path pathToRequestFile = Paths.get(".").resolve(requestResource.substring(1));
            boolean fileExists = Files.exists(pathToRequestFile);

            if (fileExists) {
              responseHeaders += "Server: Kevin Ngo's local server\r\n";

              // if (requestResource.endsWith("html")) {
              // Stream<String> contentStream = Files.lines(pathToRequestFile);
              // byte[] content = contentStream.collect(Collectors.joining("\n")).getBytes();
              // responseHeaders += "Content-Type: text/html\n";
              // responseHeaders += "Content-Length: " + content.length + "\n\n";

              // // convert string to bytes
              // responseBody = content;
              // contentStream.close();
              // } else if (requestResource.endsWith("jpeg")) {
              // byte[] contentBytes = Files.readAllBytes(pathToRequestFile);

              // responseHeaders += "Content-Type: image/jpeg\n";
              // responseHeaders += "Content-Length: " + contentBytes.length + "\n\n";

              // // convert string to bytes
              // responseBody = contentBytes;
              // }

              byte[] contentBytes = Files.readAllBytes(pathToRequestFile);
              String contentType = Files.probeContentType(pathToRequestFile);
              if (contentType == null) {
                contentType = "application/octet-stream";
              }
              responseHeaders += "Content-Type: " + contentType + "\r\n";
              responseHeaders += "Content-Length: " + contentBytes.length + "\r\n\r\n";

              responseBody = contentBytes;
            } else {
              byte[] notFoundMessage = "Resource Not Found".getBytes();

              responseHeaders = "HTTP/1.1 404 Not Found\r\n";
              responseHeaders += "Server: Kevin Ngo's local server\r\n";
              responseHeaders += "Content-Type: text/plain\r\n";
              responseHeaders += "Content-Length: " + notFoundMessage.length + "\r\n\r\n";

              responseBody = notFoundMessage;
            }
          }

          // send reply
          DataOutputStream outToClient = new DataOutputStream(connectionSocket.getOutputStream());
          outToClient.writeBytes(responseHeaders);
          outToClient.write(responseBody);
        }
      } // end of while (true)
      connectionSocket.close();
      serverSocket.close();
    } catch (IOException e) {
      serverSocket.close();
      throw new Exception(e.getMessage());
    }
  } // end of main()
}
