FROM php:8.2-cli

RUN apt-get update \
    && docker-php-ext-install pdo pdo_mysql \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /var/www/html

COPY . /var/www/html/
COPY docker/start-apache.sh /usr/local/bin/start-apache.sh

RUN mkdir -p /var/www/html/storage/uploads/foto /var/www/html/storage/generated_letters \
    && chmod +x /usr/local/bin/start-apache.sh \
    && chown -R www-data:www-data /var/www/html

CMD ["start-apache.sh"]
