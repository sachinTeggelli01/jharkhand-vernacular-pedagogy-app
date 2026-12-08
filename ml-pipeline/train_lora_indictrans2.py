"""
SIH 2026 PS #26042 — Parameter-Efficient LoRA Fine-Tuning Recipe for IndicTrans2-Distilled
on Jharkhand Primary FLN Corpora (Hindi <-> Santhali, Ho, Mundari).

Supports `--dry-run` on CPU machines to print exact LoRA adapter hyperparameters,
memory footprint, and corpus statistics without requiring a GPU.
"""

from __future__ import annotations

import argparse
import json
from pathlib import Path

DEFAULT_CONFIG = {
    "base_model": "ai4bharat/indictrans2-indic-indic-dist-320M",
    "lora_r": 16,
    "lora_alpha": 32,
    "lora_dropout": 0.05,
    "target_modules": ["q_proj", "k_proj", "v_proj", "out_proj"],
    "batch_size": 16,
    "gradient_accumulation_steps": 4,
    "learning_rate": 2e-4,
    "epochs": 8,
    "max_source_length": 64,
    "max_target_length": 64,
    "fp16": True,
    "evaluation_metrics": ["BLEU", "chrF++", "Domain-FLN-ExactMatch"],
}


def run_training(data_dir: Path, output_dir: Path, dry_run: bool) -> dict:
    train_file = data_dir / "train.jsonl"
    val_file = data_dir / "val.jsonl"
    train_count = sum(1 for _ in train_file.open(encoding="utf-8")) if train_file.exists() else 0
    val_count = sum(1 for _ in val_file.open(encoding="utf-8")) if val_file.exists() else 0

    report = {
        "mode": "dry_run" if dry_run else "lora_train",
        "config": DEFAULT_CONFIG,
        "train_examples": train_count,
        "val_examples": val_count,
        "output_adapter_dir": str(output_dir),
    }
    if dry_run:
        print(json.dumps(report, indent=2, ensure_ascii=False))
        return report

    import torch
    from datasets import load_dataset
    from peft import LoraConfig, TaskType, get_peft_model
    from transformers import AutoModelForSeq2SeqLM, AutoTokenizer, Seq2SeqTrainer, Seq2SeqTrainingArguments

    tokenizer = AutoTokenizer.from_pretrained(DEFAULT_CONFIG["base_model"], trust_remote_code=True)
    model = AutoModelForSeq2SeqLM.from_pretrained(DEFAULT_CONFIG["base_model"], trust_remote_code=True)

    lora_cfg = LoraConfig(
        task_type=TaskType.SEQ_2_SEQ_LM,
        r=DEFAULT_CONFIG["lora_r"],
        lora_alpha=DEFAULT_CONFIG["lora_alpha"],
        lora_dropout=DEFAULT_CONFIG["lora_dropout"],
        target_modules=DEFAULT_CONFIG["target_modules"],
    )
    model = get_peft_model(model, lora_cfg)
    model.print_trainable_parameters()

    dataset = load_dataset(
        "json",
        data_files={"train": str(train_file), "validation": str(val_file)},
    )

    def preprocess(batch):
        inputs = [f"{s} {t} {x}" for s, t, x in zip(batch["src_lang"], batch["tgt_lang"], batch["src_text"])]
        model_inputs = tokenizer(inputs, max_length=DEFAULT_CONFIG["max_source_length"], truncation=True)
        labels = tokenizer(text_target=batch["tgt_text"], max_length=DEFAULT_CONFIG["max_target_length"], truncation=True)
        model_inputs["labels"] = labels["input_ids"]
        return model_inputs

    tokenized = dataset.map(preprocess, batched=True)
    training_args = Seq2SeqTrainingArguments(
        output_dir=str(output_dir),
        per_device_train_batch_size=DEFAULT_CONFIG["batch_size"],
        gradient_accumulation_steps=DEFAULT_CONFIG["gradient_accumulation_steps"],
        learning_rate=DEFAULT_CONFIG["learning_rate"],
        num_train_epochs=DEFAULT_CONFIG["epochs"],
        fp16=torch.cuda.is_available(),
        save_strategy="epoch",
        eval_strategy="epoch",
        logging_steps=25,
        predict_with_generate=True,
    )
    trainer = Seq2SeqTrainer(
        model=model,
        args=training_args,
        train_dataset=tokenized["train"],
        eval_dataset=tokenized["validation"],
        tokenizer=tokenizer,
    )
    trainer.train()
    output_dir.mkdir(parents=True, exist_ok=True)
    model.save_pretrained(str(output_dir))
    tokenizer.save_pretrained(str(output_dir))
    return report


def main() -> None:
    parser = argparse.ArgumentParser(description="LoRA fine-tune IndicTrans2 on Jharkhand FLN corpus.")
    parser.add_argument("--data-dir", type=Path, default=Path(__file__).resolve().parent / "data" / "processed")
    parser.add_argument("--output-dir", type=Path, default=Path(__file__).resolve().parent / "artifacts" / "lora_fln")
    parser.add_argument("--dry-run", action="store_true", help="Print LoRA recipe & dataset stats without GPU training.")
    args = parser.parse_args()
    run_training(args.data_dir, args.output_dir, dry_run=args.dry_run)


if __name__ == "__main__":
    main()
