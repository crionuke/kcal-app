#!/bin/bash
set -e
set -o pipefail

ansible-playbook -i inventory/inventory.yaml playbooks/reset.yaml
