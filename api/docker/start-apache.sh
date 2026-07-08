#!/bin/sh
set -eu

PORT="${PORT:-80}"
exec php -S 0.0.0.0:"${PORT}" -t /var/www/html
