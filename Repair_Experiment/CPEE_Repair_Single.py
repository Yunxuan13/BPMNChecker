import os
import requests

model_path = "models/" + "gpt-4o/"
description_path = "models/" + "process_descriptions/"
report_path = "models/" + "gpt-4o-output/"
output_path = "models/" + "repair-gpt4o-output/"
general_prompt_path = "Prompts/General_Prompt.txt"
report_based_prompt_path = "Prompts/Report-based_Prompt.txt"

url = "https://cpee.org/llm/generic/"
llm = "gpt-4o"


def read_file(path):
    with open(path) as f:
        return f.read()


def write_file(path, text):
    with open(path, "w") as f:
        f.write(text)


# def get_prompt(file_name):
#     return read_file(prompt_path + file_name).strip()


def build_system_prompt(condition):

    if condition == "general":
        return read_file(general_prompt_path)
    else:
        return read_file(report_based_prompt_path)



def build_user_input(subset, model_name, condition):
    description = read_file(description_path + subset + "/" + model_name + ".txt")

    model = read_file(model_path + subset + "/" + model_name + ".txt")

    user_input = "Process description:\n" + description + "\n\nModel:\n" + model

    if condition == "report":
        report = read_file(report_path + subset + "/" + model_name + ".json")
        user_input = user_input + "\n\nError report (JSON):\n" + report

    return user_input


def send_request(system_prompt, user_input):
    form_data = [
        ("llm", (None, llm, "text/plain")),
        ("user_input", (None, user_input, "text/plain")),
        ("system_prompt", (None, system_prompt, "text/plain")),
        ("format", (None, "false", "text/plain")),
    ]
    return requests.post(url, files=form_data)


def repair_file(subset, file_name, condition):
    model_name = file_name.replace(".txt", "")
    save_path = output_path + condition + "/" + subset + "/"

    if os.path.exists(save_path + model_name + ".txt"):
        return "skip"

    response = send_request(build_system_prompt(condition), build_user_input(subset, model_name, condition))
    os.makedirs(save_path, exist_ok=True)

    text = response.json()["llm_response"]
    text = text.replace("```mermaid", "").replace("```", "").strip()
    write_file(save_path + model_name + ".txt", text)

    return "ok"


if __name__ == "__main__":
    ss = "domains"
    f_name = "gdpr_1_data_breach.txt"
    kind = "report"
    print(repair_file(ss, f_name, kind))
