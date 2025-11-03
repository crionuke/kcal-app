#!/bin/bash
echo "{{ ghcr_token }}" | docker login ghcr.io -u crionuke --password-stdin
