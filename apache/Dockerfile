FROM httpd:2.4

WORKDIR /var/www/html

COPY server.key /usr/local/apache2/conf/
COPY server.crt /usr/local/apache2/conf/
COPY httpd.conf /usr/local/apache2/conf/httpd.conf
COPY httpd-ssl.conf /usr/local/apache2/conf/extra/httpd-ssl.conf

EXPOSE 80 443